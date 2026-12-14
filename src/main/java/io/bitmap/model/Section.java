package io.bitmap.model;

import io.bitmap.common.Checks;

public record Section(int x, int y, int size) {

    public Section {
        Checks.require(x >= 0 && y >= 0, "Coordinates cannot be negative.");
        Checks.requireValidSize(size);
    }

    public Section nw() {
        return new Section(x, y, half());
    }

    public Section ne() {
        return new Section(x + half(), y, half());
    }

    public Section se() {
        return new Section(x + half(), y + half(), half());
    }

    public Section sw() {
        return new Section(x, y + half(), half());
    }

    public boolean isPixel() {
        return size == 1;
    }

    private int half() {
        return size / 2;
    }
}
