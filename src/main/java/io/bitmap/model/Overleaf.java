package io.bitmap.model;

import java.util.Objects;

import io.bitmap.common.Checks;

public record Overleaf(
        Section section,
        int averageColor,
        double degradation
        ) {

    public Overleaf {
        Objects.requireNonNull(section, "Section cannot be null.");
        Checks.require(degradation >= 0, "Degradation cannot be negative.");
    }
}
