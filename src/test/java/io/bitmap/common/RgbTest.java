package io.bitmap.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RgbTest {

    @Test
    @DisplayName("Should compute average color")
    void computeAverageColorShouldComputeAverage() {
        int[] colors = {0xFF000000, 0xFFFFFFFF, 0xFFFF0000, 0xFF00FF00};
        assertEquals(0xFF7F7F3F, Rgb.computeAverageColor(colors));
    }

    @Test
    @DisplayName("Should preserve identical colors when computing average")
    void computeAverageColorShouldPreserveIdenticalColor() {
        int color = 0xFF123456;
        assertEquals(color, Rgb.computeAverageColor(new int[]{color, color, color, color}));
    }

    @Test
    @DisplayName("Should truncate average color components")
    void computeAverageColorShouldTruncateComponents() {
        int[] colors = {0xFF000000, 0xFF010203, 0xFF020406, 0xFF030609};
        assertEquals(0xFF010304, Rgb.computeAverageColor(colors));
    }

    @Test
    @DisplayName("Should reject null colors")
    void computeAverageColorShouldRejectNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Rgb.computeAverageColor(null)
        );
        assertEquals("Colors cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject empty colors")
    void computeAverageColorShouldRejectEmpty() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Rgb.computeAverageColor(new int[0])
        );
        assertEquals("Colors cannot be empty.", exception.getMessage());
    }

    @Test
    @DisplayName("Should compute luminance")
    void computeLuminanceShouldComputeWeightedAverage() {
        assertEquals(0.0, Rgb.computeLuminance(0xFF000000), 0.0001);
        assertEquals(255.0, Rgb.computeLuminance(0xFFFFFFFF), 0.0001);
    }

    @Test
    @DisplayName("Should compute luminance for individual color channels")
    void computeLuminanceShouldApplyChannelFactors() {
        assertEquals(0.2126 * 255, Rgb.computeLuminance(0xFFFF0000), 0.0001);
        assertEquals(0.7152 * 255, Rgb.computeLuminance(0xFF00FF00), 0.0001);
        assertEquals(0.0722 * 255, Rgb.computeLuminance(0xFF0000FF), 0.0001);
    }

    @Test
    @DisplayName("Should extract red channel")
    void redShouldExtractRedChannel() {
        assertEquals(255, Rgb.red(0xFFFF8040));
        assertEquals(128, Rgb.red(0xFF804020));
        assertEquals(0, Rgb.red(0xFF0080FF));
    }

    @Test
    @DisplayName("Should extract green channel")
    void greenShouldExtractGreenChannel() {
        assertEquals(128, Rgb.green(0xFFFF8040));
        assertEquals(64, Rgb.green(0xFF804020));
        assertEquals(0, Rgb.green(0xFFFF00FF));
    }

    @Test
    @DisplayName("Should extract blue channel")
    void blueShouldExtractBlueChannel() {
        assertEquals(64, Rgb.blue(0xFFFF8040));
        assertEquals(32, Rgb.blue(0xFF804020));
        assertEquals(0, Rgb.blue(0xFFFFFF00));
    }

}
