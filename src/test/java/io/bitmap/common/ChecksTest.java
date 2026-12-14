package io.bitmap.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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

    @ParameterizedTest()
    @ValueSource(ints = {-1, 0})
    @DisplayName("Should throw when size is negative or zero.")
    void requireValidSizeShouldThrowWhenSizeIsNegativeOrZero(int size) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireValidSize(size)
        );
        assertEquals("Size must be positive.", exception.getMessage());
    }

    @ParameterizedTest()
    @ValueSource(ints = {3, 5})
    @DisplayName("Should throw when size is not a power of two.")
    void requireValidSizeShouldThrowWhenSizeIsNotAPowerOfTwo(int size) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireValidSize(size));
        assertEquals("Size must be a power of 2.", exception.getMessage());
    }
}
