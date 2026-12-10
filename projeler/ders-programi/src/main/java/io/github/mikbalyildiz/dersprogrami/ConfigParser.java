package io.github.mikbalyildiz.dersprogrami;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads the plain text configuration format described in the README.
 *
 * <pre>
 * gunler: Pazartesi, Sali, Carsamba
 * saat: 6
 * ardisik: 2
 * ogretmen: Ayse | Pazartesi-1, Sali-2
 * sinif: 9-A | Matematik=Ayse:5, Fizik=Mehmet:3
 * </pre>
 *
 * Errors are reported with the offending line number so that a typo in a
 * large file is easy to find.
 */
public final class ConfigParser {

    private ConfigParser() {
    }

    public static Config parse(Path file) throws IOException {
        return parse(Files.readString(file, StandardCharsets.UTF_8));
    }

    public static Config parse(String text) {
        List<String> days = null;
        int periods = -1;
        int maxConsecutive = Integer.MAX_VALUE;
        // Teacher lines are kept raw until the day list is known, so that the
        // order of lines in the file does not matter.
        Map<String, String> teacherSlots = new LinkedHashMap<>();
        Map<String, Integer> teacherLines = new LinkedHashMap<>();
        List<Config.SchoolClass> classes = new ArrayList<>();
        List<Integer> classLines = new ArrayList<>();

        String[] lines = text.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            int lineNo = i + 1;
            String line = lines[i].strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int colon = line.indexOf(':');
            if (colon < 0) {
                throw error(lineNo, "expected 'key: value'");
            }
            String key = line.substring(0, colon).strip().toLowerCase();
            String value = line.substring(colon + 1).strip();
            switch (key) {
                case "gunler" -> days = splitList(value);
                case "saat" -> periods = positiveInt(value, lineNo);
                case "ardisik" -> maxConsecutive = positiveInt(value, lineNo);
                case "ogretmen" -> {
                    String[] parts = value.split("\\|", 2);
                    String name = parts[0].strip();
                    if (name.isEmpty()) {
                        throw error(lineNo, "teacher name is empty");
                    }
                    if (teacherSlots.containsKey(name)) {
                        throw error(lineNo, "teacher '" + name + "' declared twice");
                    }
                    teacherSlots.put(name, parts.length > 1 ? parts[1] : "");
                    teacherLines.put(name, lineNo);
                }
                case "sinif" -> {
                    classes.add(parseClass(value, lineNo));
                    classLines.add(lineNo);
                }
                default -> throw error(lineNo, "unknown key '" + key + "'");
            }
        }

        if (days == null || days.isEmpty()) {
            throw new IllegalArgumentException("missing 'gunler' line");
        }
        if (periods < 0) {
            throw new IllegalArgumentException("missing 'saat' line");
        }

        Map<String, Set<Integer>> unavailable = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : teacherSlots.entrySet()) {
            Set<Integer> busy = new HashSet<>();
            for (String token : splitList(e.getValue())) {
                busy.add(parseSlot(token, days, periods, teacherLines.get(e.getKey())));
            }
            unavailable.put(e.getKey(), busy);
        }

        for (int c = 0; c < classes.size(); c++) {
            for (Config.Lesson lesson : classes.get(c).lessons()) {
                if (!unavailable.containsKey(lesson.teacher())) {
                    throw error(classLines.get(c), "unknown teacher '" + lesson.teacher() + "'");
                }
            }
        }
        return new Config(days, periods, maxConsecutive, unavailable, classes);
    }

    private static Config.SchoolClass parseClass(String value, int lineNo) {
        String[] parts = value.split("\\|", 2);
        String name = parts[0].strip();
        if (name.isEmpty() || parts.length < 2) {
            throw error(lineNo, "expected 'Class | Lesson=Teacher:hours, ...'");
        }
        List<Config.Lesson> lessons = new ArrayList<>();
        for (String item : splitList(parts[1])) {
            int eq = item.indexOf('=');
            int colon = item.lastIndexOf(':');
            if (eq <= 0 || colon < eq) {
                throw error(lineNo, "malformed lesson '" + item + "'");
            }
            String lesson = item.substring(0, eq).strip();
            String teacher = item.substring(eq + 1, colon).strip();
            int hours = positiveInt(item.substring(colon + 1).strip(), lineNo);
            lessons.add(new Config.Lesson(lesson, teacher, hours));
        }
        return new Config.SchoolClass(name, lessons);
    }

    private static int parseSlot(String token, List<String> days, int periods, int lineNo) {
        int dash = token.lastIndexOf('-');
        if (dash <= 0) {
            throw error(lineNo, "expected 'Day-Period', got '" + token + "'");
        }
        int day = days.indexOf(token.substring(0, dash).strip());
        if (day < 0) {
            throw error(lineNo, "unknown day in '" + token + "'");
        }
        int period = positiveInt(token.substring(dash + 1).strip(), lineNo);
        if (period > periods) {
            throw error(lineNo, "period out of range in '" + token + "'");
        }
        return day * periods + period - 1;
    }

    private static List<String> splitList(String value) {
        List<String> out = new ArrayList<>();
        for (String s : value.split(",")) {
            if (!s.isBlank()) {
                out.add(s.strip());
            }
        }
        return out;
    }

    private static int positiveInt(String s, int lineNo) {
        try {
            int n = Integer.parseInt(s);
            if (n <= 0) {
                throw error(lineNo, "expected a positive number, got " + n);
            }
            return n;
        } catch (NumberFormatException e) {
            throw error(lineNo, "expected a number, got '" + s + "'");
        }
    }

    private static IllegalArgumentException error(int lineNo, String message) {
        return new IllegalArgumentException("line " + lineNo + ": " + message);
    }
}
