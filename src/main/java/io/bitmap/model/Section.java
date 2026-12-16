package io.bitmap.model;

import java.util.Objects;

import io.bitmap.common.Checks;

public record Section(int x, int y, int size) {

    public Section {
        Checks.require(x >= 0 && y >= 0, "Coordinates cannot be negative.");
        Checks.requireValidSize(size);
    }

    public Section child(Quadrant quadrant) {
        Objects.requireNonNull(quadrant, "Quadrant cannot be null.");
        int half = size / 2;

        return switch (quadrant) {
            case NW ->
                new Section(x, y, half);
            case NE ->
                new Section(x + half, y, half);
            case SE ->
                new Section(x + half, y + half, half);
            case SW ->
                new Section(x, y + half, half);
        };
    }

    public boolean isPixel() {
        return size == 1;
    }

    public boolean containsSection(Section other) {
        return other.x() >= x && other.y() >= y
                && other.x() + other.size() <= x + size
                && other.y() + other.size() <= y + size;
    }
}
