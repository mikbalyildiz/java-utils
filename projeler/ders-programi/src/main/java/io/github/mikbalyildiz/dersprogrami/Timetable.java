package io.github.mikbalyildiz.dersprogrami;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A finished weekly schedule. For every class and slot it stores which of the
 * class's lessons is taught there, or {@code null} for a free period.
 */
public final class Timetable {

    private final Config config;
    private final Config.Lesson[][] grid;

    Timetable(Config config, Config.Lesson[][] grid) {
        this.config = config;
        this.grid = grid;
    }

    public Config config() {
        return config;
    }

    /** Lesson of class {@code classIndex} in {@code slot}, or {@code null}. */
    public Config.Lesson lessonAt(int classIndex, int slot) {
        return grid[classIndex][slot];
    }

    /** Names of the classes the teacher meets in {@code slot}; normally zero or one. */
    public List<String> classesOf(String teacher, int slot) {
        List<String> out = new ArrayList<>();
        for (int c = 0; c < grid.length; c++) {
            Config.Lesson lesson = grid[c][slot];
            if (lesson != null && lesson.teacher().equals(teacher)) {
                out.add(config.classes().get(c).name());
            }
        }
        return out;
    }

    /** Lesson the teacher gives in {@code slot}, together with the class, or {@code null}. */
    public String teacherCell(String teacher, int slot) {
        for (int c = 0; c < grid.length; c++) {
            Config.Lesson lesson = grid[c][slot];
            if (lesson != null && lesson.teacher().equals(teacher)) {
                return config.classes().get(c).name() + " " + lesson.name();
            }
        }
        return null;
    }

    /** Hours of the given lesson scheduled for the class over the week. */
    public int hoursOf(int classIndex, Config.Lesson lesson) {
        return (int) Arrays.stream(grid[classIndex]).filter(lesson::equals).count();
    }
}
