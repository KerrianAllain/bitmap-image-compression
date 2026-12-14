package io.bitmap.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChecksTest {

    @Test
    @DisplayName("Should not throw when condition is true")
    void requireShouldNotThrowWhenConditionIsTrue() {
        assertDoesNotThrow(() -> Checks.require(true, "Error"));
    }

    @Test
    @DisplayName("Should throw when condition is false")
    void requireShouldThrowWhenConditionIsFalse() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.require(false, "Invalid condition.")
        );

        assertEquals("Invalid condition.", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw when description is null")
    void requireShouldThrowWhenDescriptionIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Checks.require(true, null)
        );
        assertEquals("Description cannot be null.", exception.getMessage());
    }
}
