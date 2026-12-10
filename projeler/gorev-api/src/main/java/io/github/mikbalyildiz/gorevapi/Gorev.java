package io.github.mikbalyildiz.gorevapi;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A single to-do item ("görev").
 *
 * @param id          unique identifier assigned by the repository
 * @param baslik      title, required
 * @param aciklama    optional description
 * @param tamamlandi  whether the task is done
 * @param olusturulma creation timestamp in ISO-8601 format
 */
public record Gorev(long id, String baslik, String aciklama, boolean tamamlandi, String olusturulma) {

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("baslik", baslik);
        map.put("aciklama", aciklama);
        map.put("tamamlandi", tamamlandi);
        map.put("olusturulma", olusturulma);
        return map;
    }

    public static Gorev fromMap(Map<?, ?> map) {
        Object id = map.get("id");
        Object aciklama = map.get("aciklama");
        Object olusturulma = map.get("olusturulma");
        return new Gorev(
                id instanceof Number ? ((Number) id).longValue() : 0L,
                String.valueOf(map.get("baslik")),
                aciklama == null ? "" : String.valueOf(aciklama),
                Boolean.TRUE.equals(map.get("tamamlandi")),
                olusturulma == null ? "" : String.valueOf(olusturulma));
    }
}
