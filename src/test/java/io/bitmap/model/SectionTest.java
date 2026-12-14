package io.bitmap.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SectionTest {

    @Test
    @DisplayName("Should create a valid section")
    void constructorShouldCreateValidSection() {
        Section section = new Section(2, 4, 8);

        assertEquals(2, section.x());
        assertEquals(4, section.y());
        assertEquals(8, section.length());
    }

    @ParameterizedTest(name = "x={0}, y={1}")
    @CsvSource({"-1,  0", "0, -1", "-1, -1"})
    @DisplayName("Should reject negative coordinates")
    void constructorShouldRejectNegativeCoordinates(int x, int y) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Section(x, y, 4)
        );
        assertEquals("Coordinates cannot be negative.", exception.getMessage());
    }

    @ParameterizedTest(name = "length={0}")
    @ValueSource(ints = {0, -1, -4})
    @DisplayName("Should reject non-positive lengths")
    void constructorShouldRejectNonPositiveLengths(int length) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Section(0, 0, length)
        );
        assertEquals("Length must be positive.", exception.getMessage());
    }

    @ParameterizedTest(name = "length={0}")
    @ValueSource(ints = {3, 5, 6, 7, 12})
    @DisplayName("Should reject lengths that are not powers of two")
    void constructorShouldRejectNonPowerOfTwoLengths(int length) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Section(0, 0, length)
        );
        assertEquals("Length must be a power of 2.", exception.getMessage());
    }

    @Test
    @DisplayName("Should identify pixel sections")
    void isPixelShouldReturnTrueOnlyForUnitLength() {
        assertTrue(new Section(0, 0, 1).isPixel());
        assertFalse(new Section(0, 0, 2).isPixel());
    }

    @Test
    @DisplayName("Should subdivide section into northwest region")
    void nwShouldReturnCorrectSection() {
        assertEquals(new Section(0, 0, 2), new Section(0, 0, 4).nw());
    }

    @Test
    @DisplayName("Should subdivide section into northeast region")
    void neShouldReturnCorrectSection() {
        assertEquals(new Section(2, 0, 2), new Section(0, 0, 4).ne());
    }

    @Test
    @DisplayName("Should subdivide section into southeast region")
    void seShouldReturnCorrectSection() {
        assertEquals(new Section(2, 2, 2), new Section(0, 0, 4).se());
    }

    @Test
    @DisplayName("Should subdivide section into southwest region")
    void swShouldReturnCorrectSection() {
        assertEquals(new Section(0, 2, 2), new Section(0, 0, 4).sw());
    }

    @Test
    @DisplayName("Should preserve coordinates when subdividing a non-origin section")
    void subdivisionShouldPreserveParentCoordinates() {
        Section section = new Section(4, 8, 8);

        assertEquals(new Section(4, 8, 4), section.nw());
        assertEquals(new Section(8, 8, 4), section.ne());
        assertEquals(new Section(8, 12, 4), section.se());
        assertEquals(new Section(4, 12, 4), section.sw());
    }
}
