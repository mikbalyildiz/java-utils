package io.github.mikbalyildiz.notdefteri;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Column weights used to compute a student's overall score.
 *
 * <p>Weights are relative: {@code vize=40,final=60} and {@code vize=2,final=3} are equivalent.
 * A missing score counts as zero.
 */
public final class Weights {

    private final Map<String, Double> weights;
    private final double total;

    public Weights(Map<String, Double> weights) {
        if (weights.isEmpty()) {
            throw new IllegalArgumentException("En az bir ağırlık tanımlanmalı.");
        }
        double sum = 0;
        for (Map.Entry<String, Double> e : weights.entrySet()) {
            if (e.getValue() < 0) {
                throw new IllegalArgumentException("Ağırlık negatif olamaz: " + e.getKey());
            }
            sum += e.getValue();
        }
        if (sum <= 0) {
            throw new IllegalArgumentException("Ağırlıkların toplamı sıfırdan büyük olmalı.");
        }
        this.weights = Collections.unmodifiableMap(new LinkedHashMap<>(weights));
        this.total = sum;
    }

    /** Default Turkish university scheme: 40% midterm, 60% final. */
    public static Weights defaults() {
        Map<String, Double> map = new LinkedHashMap<>();
        map.put("vize", 40.0);
        map.put("final", 60.0);
        return new Weights(map);
    }

    /** Parses a specification such as {@code vize=30,odev=10,final=60}. */
    public static Weights parse(String spec) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (String part : spec.split(",")) {
            if (part.isBlank()) {
                continue;
            }
            String[] kv = part.split("=", 2);
            if (kv.length != 2) {
                throw new IllegalArgumentException("Geçersiz ağırlık: '" + part + "' (örnek: vize=40)");
            }
            try {
                map.put(CsvReader.normalizeColumn(kv[0]), Double.parseDouble(kv[1].trim().replace("%", "")));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Geçersiz ağırlık değeri: '" + part + "'", e);
            }
        }
        return new Weights(map);
    }

    public Map<String, Double> asMap() {
        return weights;
    }

    /** Returns the weight of a column as a percentage of the total. */
    public double percent(String column) {
        return weights.getOrDefault(column, 0.0) * 100.0 / total;
    }

    /** Computes the weighted average of a student's scores, rounded to two decimals. */
    public double average(Student student) {
        double sum = 0;
        for (Map.Entry<String, Double> e : weights.entrySet()) {
            Double score = student.score(e.getKey());
            sum += (score == null ? 0 : score) * e.getValue();
        }
        return Math.round(sum / total * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (String column : weights.keySet()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(column).append(" %").append(Format.number(percent(column)));
        }
        return sb.toString();
    }
}
