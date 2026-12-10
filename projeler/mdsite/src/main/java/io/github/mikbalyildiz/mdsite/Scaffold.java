package io.github.mikbalyildiz.mdsite;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Creates a small, ready-to-build sample site from files bundled in the jar. */
public final class Scaffold {

    static final List<String> FILES = List.of(
            "mdsite.properties", "hakkinda.md", "ilk-yazi.md", "markdown-rehberi.md", "kapak.svg");

    private Scaffold() {
    }

    /** Writes the sample files into {@code folder}, which must be missing or empty. */
    public static void create(Path folder) throws IOException {
        if (Files.exists(folder)) {
            try (var entries = Files.list(folder)) {
                if (entries.findAny().isPresent()) {
                    throw new IOException("Klasör boş değil: " + folder);
                }
            }
        }
        Files.createDirectories(folder);
        for (String name : FILES) {
            try (InputStream in = Scaffold.class.getResourceAsStream("/scaffold/" + name)) {
                if (in == null) {
                    throw new IOException("Örnek dosya pakette bulunamadı: " + name);
                }
                Files.copy(in, folder.resolve(name));
            }
        }
    }
}
