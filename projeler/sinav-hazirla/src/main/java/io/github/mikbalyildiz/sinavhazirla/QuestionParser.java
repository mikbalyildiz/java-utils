package io.github.mikbalyildiz.sinavhazirla;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the Markdown-like question bank format.
 *
 * <pre>
 * ## Which keyword declares a constant in Java? #variables
 * puan: 5
 * - const
 * * final
 * - static
 * - let
 * </pre>
 *
 * A question starts with a {@code ##} heading. A trailing {@code #tag} on the heading sets
 * the topic. Lines that are neither options nor a {@code puan:} line extend the question
 * text, which allows multi-line stems and short code snippets. Options start with
 * {@code -} and the single correct option starts with {@code *}. Anything before the first
 * heading (a title, notes) is ignored, as are lines starting with {@code >}.
 */
public final class QuestionParser {

    /** Default score for a question that does not declare its own. */
    public static final double DEFAULT_POINTS = 5.0;

    private static final Pattern TOPIC_SUFFIX = Pattern.compile("\\s+#([\\p{L}\\p{N}_-]+)\\s*$");
    private static final Pattern POINTS_LINE =
            Pattern.compile("^puan\\s*[:=]\\s*([0-9]+(?:[.,][0-9]+)?)\\s*$", Pattern.CASE_INSENSITIVE);

    public List<Question> parse(Path file) throws IOException {
        return parse(Files.readString(file, StandardCharsets.UTF_8));
    }

    public List<Question> parse(String source) {
        List<Question> questions = new ArrayList<>();
        Draft draft = null;
        String[] lines = source.replace("\r\n", "\n").split("\n", -1);

        for (int i = 0; i < lines.length; i++) {
            int lineNo = i + 1;
            String line = lines[i].strip();

            if (line.startsWith("## ")) {
                if (draft != null) {
                    questions.add(draft.build(questions.size() + 1));
                }
                draft = new Draft(lineNo);
                String heading = line.substring(3).strip();
                Matcher m = TOPIC_SUFFIX.matcher(heading);
                if (m.find()) {
                    draft.topic = m.group(1).toLowerCase(Locale.ROOT);
                    heading = heading.substring(0, m.start()).strip();
                }
                draft.text.append(heading);
                continue;
            }
            if (draft == null || line.startsWith(">")) {
                continue;
            }

            Matcher points = POINTS_LINE.matcher(line);
            if (points.matches()) {
                draft.points = Double.parseDouble(points.group(1).replace(',', '.'));
            } else if (line.startsWith("- ") || line.startsWith("* ")) {
                if (line.charAt(0) == '*') {
                    if (draft.correct >= 0) {
                        throw new QuestionFormatException(lineNo, "more than one option is marked with '*'");
                    }
                    draft.correct = draft.options.size();
                }
                draft.options.add(line.substring(2).strip());
            } else if (!line.isEmpty()) {
                if (!draft.options.isEmpty()) {
                    throw new QuestionFormatException(lineNo, "question text found after the options: " + line);
                }
                draft.text.append('\n').append(lines[i].stripTrailing());
            }
        }
        if (draft != null) {
            questions.add(draft.build(questions.size() + 1));
        }
        return questions;
    }

    /** Mutable accumulator for the question currently being read. */
    private static final class Draft {
        final int startLine;
        final StringBuilder text = new StringBuilder();
        final List<String> options = new ArrayList<>();
        int correct = -1;
        String topic;
        double points = DEFAULT_POINTS;

        Draft(int startLine) {
            this.startLine = startLine;
        }

        Question build(int number) {
            if (text.toString().isBlank()) {
                throw new QuestionFormatException(startLine, "question text is empty");
            }
            if (options.size() < 4 || options.size() > 5) {
                throw new QuestionFormatException(startLine,
                        "a question needs 4 or 5 options, found " + options.size());
            }
            if (correct < 0) {
                throw new QuestionFormatException(startLine, "no option is marked as correct with '*'");
            }
            return new Question(number, text.toString().strip(), options, correct, topic, points);
        }
    }
}
