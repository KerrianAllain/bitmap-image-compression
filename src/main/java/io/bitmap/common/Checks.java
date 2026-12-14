package io.bitmap.common;

import java.util.Objects;

public final class Checks {

    public static void require(boolean condition, String description) {
        Objects.requireNonNull(description, "Description cannot be null.");
        if (!condition) {
            throw new IllegalArgumentException(description);
        }
    }

    public static void requireValidSize(int size) {
        require(size > 0, "Size must be positive.");
        require(Integer.bitCount(size) == 1, "Size must be a power of 2.");
    }

    private Checks() {
    }
}
