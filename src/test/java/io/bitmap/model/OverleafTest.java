package io.bitmap.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OverleafTest {

    private static final Section SECTION = new Section(0, 0, 2);

    @Test
    @DisplayName("Should create a valid overleaf")
    void constructorShouldCreateValidOverleaf() {
        Overleaf overleaf = new Overleaf(SECTION, 0xFF808080, 12.5);
        assertEquals(SECTION, overleaf.section());
        assertEquals(0xFF808080, overleaf.averageColor());
        assertEquals(12.5, overleaf.degradation());
    }

    @Test
    @DisplayName("Should accept zero degradation")
    void constructorShouldAcceptZeroDegradation() {
        Overleaf overleaf = new Overleaf(SECTION, 0xFF808080, 0.0);
        assertEquals(0.0, overleaf.degradation());
    }

    @Test
    @DisplayName("Should reject a null section")
    void constructorShouldRejectNullSection() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Overleaf(null, 0xFF808080, 0.0)
        );
        assertEquals("Section cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative degradation")
    void constructorShouldRejectNegativeDegradation() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Overleaf(SECTION, 0xFF808080, -0.1)
        );
        assertEquals("Degradation cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject NaN degradation")
    void constructorShouldRejectNaNDegradation() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Overleaf(SECTION, 0xFF808080, Double.NaN)
        );
        assertEquals("Degradation cannot be negative.", exception.getMessage());
    }
}
