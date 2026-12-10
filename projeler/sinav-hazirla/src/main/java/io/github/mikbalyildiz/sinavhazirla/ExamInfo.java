package io.github.mikbalyildiz.sinavhazirla;

/**
 * Header details printed on every booklet.
 *
 * @param school school name
 * @param course course name
 * @param date   exam date as free text
 */
public record ExamInfo(String school, String course, String date) {
}
