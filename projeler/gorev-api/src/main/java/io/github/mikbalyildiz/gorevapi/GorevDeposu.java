package io.github.mikbalyildiz.gorevapi;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Thread-safe task repository backed by a JSON file.
 *
 * <p>The whole collection is kept in memory and rewritten to disk after every
 * change. Writes go to a temporary file first and are then moved into place so
 * that a crash never leaves a half-written file behind.
 */
public class GorevDeposu {

    private final Path dosya;
    private final TreeMap<Long, Gorev> gorevler = new TreeMap<>();
    private long sonId;

    public GorevDeposu(Path dosya) {
        this.dosya = dosya;
        yukle();
    }

    public synchronized List<Gorev> tumu() {
        return new ArrayList<>(gorevler.values());
    }

    public synchronized List<Gorev> durumaGore(boolean tamamlandi) {
        List<Gorev> sonuc = new ArrayList<>();
        for (Gorev g : gorevler.values()) {
            if (g.tamamlandi() == tamamlandi) {
                sonuc.add(g);
            }
        }
        return sonuc;
    }

    public synchronized Optional<Gorev> bul(long id) {
        return Optional.ofNullable(gorevler.get(id));
    }

    public synchronized Gorev ekle(String baslik, String aciklama, boolean tamamlandi) {
        Gorev gorev = new Gorev(++sonId, baslik, aciklama == null ? "" : aciklama, tamamlandi,
                Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        gorevler.put(gorev.id(), gorev);
        kaydet();
        return gorev;
    }

    public synchronized Optional<Gorev> guncelle(long id, String baslik, String aciklama, boolean tamamlandi) {
        Gorev mevcut = gorevler.get(id);
        if (mevcut == null) {
            return Optional.empty();
        }
        Gorev yeni = new Gorev(id, baslik, aciklama == null ? "" : aciklama, tamamlandi, mevcut.olusturulma());
        gorevler.put(id, yeni);
        kaydet();
        return Optional.of(yeni);
    }

    public synchronized boolean sil(long id) {
        if (gorevler.remove(id) == null) {
            return false;
        }
        kaydet();
        return true;
    }

    private void yukle() {
        if (!Files.exists(dosya)) {
            return;
        }
        try {
            String icerik = Files.readString(dosya, StandardCharsets.UTF_8);
            if (icerik.isBlank()) {
                return;
            }
            Object kok = Json.parse(icerik);
            if (!(kok instanceof List)) {
                throw new IllegalStateException("Expected a JSON array in " + dosya);
            }
            for (Object oge : (List<?>) kok) {
                Gorev g = Gorev.fromMap((Map<?, ?>) oge);
                gorevler.put(g.id(), g);
                sonId = Math.max(sonId, g.id());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + dosya, e);
        }
    }

    private void kaydet() {
        List<Map<String, Object>> liste = new ArrayList<>();
        for (Gorev g : gorevler.values()) {
            liste.add(g.toMap());
        }
        try {
            Path ust = dosya.toAbsolutePath().getParent();
            if (ust != null) {
                Files.createDirectories(ust);
            }
            Path gecici = dosya.resolveSibling(dosya.getFileName() + ".tmp");
            Files.writeString(gecici, Json.writePretty(liste) + "\n", StandardCharsets.UTF_8);
            Files.move(gecici, dosya, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + dosya, e);
        }
    }
}
