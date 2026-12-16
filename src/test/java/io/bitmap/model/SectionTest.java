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
        assertEquals(8, section.size());
    }

    @ParameterizedTest
    @CsvSource({"-1, 0", "0, -1", "-1, -1"})
    @DisplayName("Should reject negative coordinates")
    void constructorShouldRejectNegativeCoordinates(int x, int y) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Section(x, y, 4)
        );
        assertEquals("Coordinates cannot be negative.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -4})
    @DisplayName("Should reject non-positive sizes")
    void constructorShouldRejectNonPositiveSizes(int size) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Section(0, 0, size)
        );
        assertEquals("Size must be positive.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 5, 6, 7, 12})
    @DisplayName("Should reject sizes that are not powers of two")
    void constructorShouldRejectNonPowerOfTwoSizes(int size) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Section(0, 0, size)
        );
        assertEquals("Size must be a power of 2.", exception.getMessage());
    }

    @Test
    @DisplayName("Should identify pixel sections")
    void isPixelShouldReturnTrueOnlyForUnitSize() {
        assertTrue(new Section(0, 0, 1).isPixel());
        assertFalse(new Section(0, 0, 2).isPixel());
    }

    @Test
    @DisplayName("Should reject a null quadrant")
    void childShouldRejectNullQuadrant() {
        Section section = new Section(0, 0, 4);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> section.child(null)
        );
        assertEquals("Quadrant cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should subdivide into the northwest section")
    void childShouldReturnNorthwestSection() {
        assertEquals(new Section(0, 0, 2), new Section(0, 0, 4).child(Quadrant.NW));
    }

    @Test
    @DisplayName("Should subdivide into the northeast section")
    void childShouldReturnNortheastSection() {
        assertEquals(new Section(2, 0, 2), new Section(0, 0, 4).child(Quadrant.NE));
    }

    @Test
    @DisplayName("Should subdivide into the southeast section")
    void childShouldReturnSoutheastSection() {
        assertEquals(new Section(2, 2, 2), new Section(0, 0, 4).child(Quadrant.SE));
    }

    @Test
    @DisplayName("Should subdivide into the southwest section")
    void childShouldReturnSouthwestSection() {
        assertEquals(new Section(0, 2, 2), new Section(0, 0, 4).child(Quadrant.SW));
    }

    @Test
    @DisplayName("Should preserve parent coordinates when subdividing")
    void childShouldPreserveParentCoordinates() {
        Section section = new Section(4, 8, 8);
        assertEquals(new Section(4, 8, 4), section.child(Quadrant.NW));
        assertEquals(new Section(8, 8, 4), section.child(Quadrant.NE));
        assertEquals(new Section(8, 12, 4), section.child(Quadrant.SE));
        assertEquals(new Section(4, 12, 4), section.child(Quadrant.SW));
    }

    @Test
    @DisplayName("Should identify a section contained within another section")
    void containsSectionShouldReturnTrueForContainedSection() {
        Section parent = new Section(0, 0, 8);
        assertTrue(parent.containsSection(new Section(2, 2, 2)));
        assertTrue(parent.containsSection(new Section(0, 0, 8)));
    }

    @Test
    @DisplayName("Should reject a section outside its boundaries")
    void containsSectionShouldReturnFalseForOutsideSection() {
        Section parent = new Section(0, 0, 8);
        assertFalse(parent.containsSection(new Section(8, 0, 1)));
        assertFalse(parent.containsSection(new Section(0, 8, 1)));
        assertFalse(parent.containsSection(new Section(7, 7, 2)));
        assertFalse(parent.containsSection(new Section(1, 1, 16)));
    }

    @Test
    @DisplayName("Should identify a section contained in a non-origin section")
    void containsSectionShouldSupportNonOriginCoordinates() {
        Section parent = new Section(4, 8, 8);
        assertTrue(parent.containsSection(new Section(8, 12, 2)));
        assertFalse(parent.containsSection(new Section(12, 12, 2)));
        assertFalse(parent.containsSection(new Section(2, 10, 2)));
    }
}
