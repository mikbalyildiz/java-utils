package io.github.mikbalyildiz.sinavhazirla;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Grades student answer sheets against the booklets they were given.
 *
 * <p>Input is a CSV file with one student per line:
 * <pre>
 * ogrenci,kitapcik,cevaplar
 * Ayşe Yılmaz,A,CBADD-ABCA
 * </pre>
 * The answer string holds one letter per question; {@code -}, {@code _}, {@code .} or a
 * space mark an empty answer. Answers may also be spread over separate columns
 * ({@code Ayşe,A,C,B,A,...}). A header line starting with {@code ogrenci} or
 * {@code student} is skipped.
 */
public final class Grader {

    /** Outcome for one student. */
    public record Result(String student, char booklet, int correct, int wrong, int blank,
                         double score, double maxScore) {
    }

    private final Map<Character, Booklet> booklets;

    public Grader(List<Booklet> booklets) {
        this.booklets = booklets.stream()
                .collect(Collectors.toMap(Booklet::letter, Function.identity()));
    }

    public List<Result> grade(Path csv) throws IOException {
        return grade(Files.readAllLines(csv, StandardCharsets.UTF_8));
    }

    public List<Result> grade(List<String> lines) {
        List<Result> results = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            if (i == 0 && !line.isEmpty() && line.charAt(0) == '﻿') {
                line = line.substring(1);
            }
            String lower = line.toLowerCase(Locale.ROOT);
            if (line.isEmpty() || lower.startsWith("ogrenci") || lower.startsWith("öğrenci")
                    || lower.startsWith("student")) {
                continue;
            }
            results.add(gradeLine(line, i + 1));
        }
        return results;
    }

    /** Grades a single student against the given booklet letter and answer string. */
    public Result grade(String student, char bookletLetter, String answers) {
        Booklet booklet = booklets.get(Character.toUpperCase(bookletLetter));
        if (booklet == null) {
            throw new IllegalArgumentException("unknown booklet '" + bookletLetter + "' for " + student);
        }
        List<Booklet.Item> items = booklet.questions();
        int correct = 0;
        int wrong = 0;
        int blank = 0;
        double score = 0;
        for (int q = 0; q < items.size(); q++) {
            char given = q < answers.length() ? Character.toUpperCase(answers.charAt(q)) : '-';
            if (given == '-' || given == '_' || given == '.' || given == ' ') {
                blank++;
            } else if (given == items.get(q).correctLetter()) {
                correct++;
                score += items.get(q).source().points();
            } else {
                wrong++;
            }
        }
        return new Result(student, booklet.letter(), correct, wrong, blank, score, booklet.totalPoints());
    }

    private Result gradeLine(String line, int lineNo) {
        String separator = line.contains(";") ? ";" : ",";
        String[] cells = line.split(separator, -1);
        if (cells.length < 3) {
            throw new IllegalArgumentException("line " + lineNo
                    + ": expected 'student,booklet,answers' but got: " + line);
        }
        String student = cells[0].strip();
        String bookletCell = cells[1].strip();
        if (bookletCell.length() != 1) {
            throw new IllegalArgumentException("line " + lineNo + ": invalid booklet '" + bookletCell + "'");
        }
        StringBuilder answers = new StringBuilder();
        if (cells.length == 3) {
            answers.append(cells[2].strip());
        } else {
            for (int c = 2; c < cells.length; c++) {
                String cell = cells[c].strip();
                answers.append(cell.isEmpty() ? '-' : cell.charAt(0));
            }
        }
        return grade(student, bookletCell.charAt(0), answers.toString());
    }
}
