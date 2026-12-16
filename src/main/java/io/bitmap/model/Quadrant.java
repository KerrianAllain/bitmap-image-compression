package io.bitmap.model;

import io.bitmap.common.Checks;

public enum Quadrant {
    NW(0),
    NE(1),
    SE(2),
    SW(3);

    private final int index;

    Quadrant(int index) {
        Checks.require(0 <= index && index < 4, "Index must be within 0..3.");
        this.index = index;
    }

    public int index() {
        return index;
    }

    public static int length() {
        return values().length;
    }
}
