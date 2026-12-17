package io.bitmap.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChecksTest {

    @Test
    @DisplayName("Should accept a valid condition")
    void requireShouldAcceptValidCondition() {
        assertDoesNotThrow(() -> Checks.require(true, "Error."));
    }

    @Test
    @DisplayName("Should reject an invalid condition")
    void requireShouldRejectInvalidCondition() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.require(false, "Error.")
        );
        assertEquals("Error.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a null description")
    void requireShouldRejectNullDescription() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Checks.require(false, null)
        );
        assertEquals("Description cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should accept valid bit counts")
    void requireValidBitCountShouldAcceptValidCounts() {
        assertDoesNotThrow(() -> Checks.requireValidBitCount(0));
        assertDoesNotThrow(() -> Checks.requireValidBitCount(32));
    }

    @Test
    @DisplayName("Should reject invalid bit counts")
    void requireValidBitCountShouldRejectInvalidCounts() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireValidBitCount(33)
        );
        assertEquals("Bit count must be within 0..32.", exception.getMessage());
    }

    @Test
    @DisplayName("Should accept valid bit sizes")
    void requireValidBitSizeShouldAcceptValidSizes() {
        assertDoesNotThrow(() -> Checks.requireValidBitSize(0, 0));
        assertDoesNotThrow(() -> Checks.requireValidBitSize(8, 1));
        assertDoesNotThrow(() -> Checks.requireValidBitSize(9, 2));
    }

    @Test
    @DisplayName("Should reject negative bit sizes")
    void requireValidBitSizeShouldRejectNegativeSizes() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireValidBitSize(-1, 1)
        );
        assertEquals("Bit size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject bit sizes exceeding capacity")
    void requireValidBitSizeShouldRejectSizesExceedingCapacity() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireValidBitSize(9, 1)
        );
        assertEquals("Bit size exceeds available capacity.", exception.getMessage());
    }

    @Test
    @DisplayName("Should accept positive powers of two")
    void requireValidSizeShouldAcceptPowersOfTwo() {
        assertDoesNotThrow(() -> Checks.requireValidSize(1));
        assertDoesNotThrow(() -> Checks.requireValidSize(2));
        assertDoesNotThrow(() -> Checks.requireValidSize(1024));
    }

    @Test
    @DisplayName("Should reject non-positive sizes")
    void requireValidSizeShouldRejectNonPositiveSizes() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireValidSize(0)
        );
        assertEquals("Size must be positive.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject sizes that are not powers of two")
    void requireValidSizeShouldRejectNonPowersOfTwo() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireValidSize(3)
        );
        assertEquals("Size must be a power of 2.", exception.getMessage());
    }
}
