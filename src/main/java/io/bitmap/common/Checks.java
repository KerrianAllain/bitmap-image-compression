package io.bitmap.common;

import java.util.Objects;

public final class Checks {

    public static void require(boolean condition, String description) {
        Objects.requireNonNull(description, "Description cannot be null.");
        if (!condition) {
            throw new IllegalArgumentException(description);
        }
    }

    private Checks() {
    }
}
