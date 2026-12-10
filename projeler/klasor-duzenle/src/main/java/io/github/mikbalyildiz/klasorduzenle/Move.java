package io.github.mikbalyildiz.klasorduzenle;

import java.nio.file.Path;

/** A single planned file move. */
public record Move(Path source, Path target) {
}
