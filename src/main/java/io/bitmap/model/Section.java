package io.bitmap.model;

import io.bitmap.common.Checks;

public record Section(int x, int y, int length) {

    public Section {
        Checks.require(x >= 0 && y >= 0, "Coordinates cannot be negative.");
        Checks.require(length > 0, "Length must be positive.");
        Checks.require(Integer.bitCount(length) == 1, "Length must be a power of 2.");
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
        return length == 1;
    }

    private int half() {
        return length / 2;
    }
}
