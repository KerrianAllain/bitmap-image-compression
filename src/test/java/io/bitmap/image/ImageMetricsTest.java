package io.bitmap.image;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ImageMetricsTest {

    private static final double DELTA = 0.0001;

    @Test
    @DisplayName("Should compute zero MSE for identical images")
    void meanSquaredErrorShouldReturnZeroForIdenticalImages() {
        BufferedImage image = createImage(2, 2, 0xFF123456);
        assertEquals(0.0, ImageMetrics.meanSquaredError(image, image), DELTA);
    }

    @Test
    @DisplayName("Should compute MSE between black and white images")
    void meanSquaredErrorShouldComputeMaximumError() {
        BufferedImage original = createImage(1, 1, 0xFF000000);
        BufferedImage reconstructed = createImage(1, 1, 0xFFFFFFFF);
        assertEquals(65025.0, ImageMetrics.meanSquaredError(original, reconstructed), DELTA);
    }

    @Test
    @DisplayName("Should compute MSE across all RGB channels")
    void meanSquaredErrorShouldComputeChannelDifferences() {
        BufferedImage original = createImage(1, 1, 0xFFFF8040);
        BufferedImage reconstructed = createImage(1, 1, 0xFFF07850);
        assertEquals((225.0 + 64.0 + 256.0) / 3, ImageMetrics.meanSquaredError(original, reconstructed), DELTA);
    }

    @Test
    @DisplayName("Should compute MSE across multiple pixels")
    void meanSquaredErrorShouldComputeAverageAcrossPixels() {
        BufferedImage original = createImage(2, 1, 0xFF000000);
        BufferedImage reconstructed = createImage(2, 1, 0xFF000000);
        reconstructed.setRGB(1, 0, 0xFFFFFFFF);
        assertEquals(65025.0 / 2, ImageMetrics.meanSquaredError(original, reconstructed), DELTA);
    }

    @Test
    @DisplayName("Should compute zero MAE for identical images")
    void meanAbsoluteErrorShouldReturnZeroForIdenticalImages() {
        BufferedImage image = createImage(2, 2, 0xFF123456);
        assertEquals(0.0, ImageMetrics.meanAbsoluteError(image, image), DELTA);
    }

    @Test
    @DisplayName("Should compute maximum MAE between black and white images")
    void meanAbsoluteErrorShouldComputeMaximumError() {
        BufferedImage original = createImage(1, 1, 0xFF000000);
        BufferedImage reconstructed = createImage(1, 1, 0xFFFFFFFF);
        assertEquals(255.0, ImageMetrics.meanAbsoluteError(original, reconstructed), DELTA);
    }

    @Test
    @DisplayName("Should compute MAE across all RGB channels")
    void meanAbsoluteErrorShouldComputeChannelDifferences() {
        BufferedImage original = createImage(1, 1, 0xFFFF8040);
        BufferedImage reconstructed = createImage(1, 1, 0xFFF07850);
        assertEquals((15.0 + 8.0 + 16.0) / 3, ImageMetrics.meanAbsoluteError(original, reconstructed), DELTA);
    }

    @Test
    @DisplayName("Should compute MAE across multiple pixels")
    void meanAbsoluteErrorShouldComputeAverageAcrossPixels() {
        BufferedImage original = createImage(2, 1, 0xFF000000);
        BufferedImage reconstructed = createImage(2, 1, 0xFF000000);
        reconstructed.setRGB(1, 0, 0xFFFFFFFF);
        assertEquals(255.0 / 2, ImageMetrics.meanAbsoluteError(original, reconstructed), DELTA);
    }

    @Test
    @DisplayName("Should return infinite PSNR for identical images")
    void peakSignalToNoiseRatioShouldReturnInfinityForIdenticalImages() {
        BufferedImage image = createImage(1, 1, 0xFF123456);
        assertEquals(Double.POSITIVE_INFINITY, ImageMetrics.peakSignalToNoiseRatio(image, image));
    }

    @Test
    @DisplayName("Should return zero PSNR for maximum error")
    void peakSignalToNoiseRatioShouldReturnZeroForMaximumError() {
        BufferedImage original = createImage(1, 1, 0xFF000000);
        BufferedImage reconstructed = createImage(1, 1, 0xFFFFFFFF);
        assertEquals(0.0, ImageMetrics.peakSignalToNoiseRatio(original, reconstructed), DELTA);
    }

    @Test
    @DisplayName("Should compute PSNR from MSE")
    void peakSignalToNoiseRatioShouldComputeFromMse() {
        assertEquals(10 * Math.log10(65025.0 / 100.0), ImageMetrics.peakSignalToNoiseRatio(100.0), DELTA);
    }

    @Test
    @DisplayName("Should return infinite PSNR when MSE is zero")
    void peakSignalToNoiseRatioShouldReturnInfinityForZeroMse() {
        assertEquals(Double.POSITIVE_INFINITY, ImageMetrics.peakSignalToNoiseRatio(0.0));
    }

    @Test
    @DisplayName("Should reject negative MSE")
    void peakSignalToNoiseRatioShouldRejectNegativeMse() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ImageMetrics.peakSignalToNoiseRatio(-1.0)
        );
        assertEquals("MSE must be finite and non-negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject NaN MSE")
    void peakSignalToNoiseRatioShouldRejectNaNMse() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ImageMetrics.peakSignalToNoiseRatio(Double.NaN)
        );
        assertEquals("MSE must be finite and non-negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject infinite MSE")
    void peakSignalToNoiseRatioShouldRejectInfiniteMse() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ImageMetrics.peakSignalToNoiseRatio(Double.POSITIVE_INFINITY)
        );
        assertEquals("MSE must be finite and non-negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null original image")
    void computeMetricShouldRejectNullOriginalImage() {
        BufferedImage image = createImage(1, 1, 0xFF000000);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> ImageMetrics.meanSquaredError(null, image)
        );
        assertEquals("Original image cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null reconstructed image")
    void computeMetricShouldRejectNullReconstructedImage() {
        BufferedImage image = createImage(1, 1, 0xFF000000);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> ImageMetrics.meanAbsoluteError(image, null)
        );
        assertEquals("Reconstructed image cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject images with different widths")
    void computeMetricShouldRejectDifferentWidths() {
        BufferedImage original = createImage(2, 1, 0xFF000000);
        BufferedImage reconstructed = createImage(1, 1, 0xFF000000);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ImageMetrics.meanSquaredError(original, reconstructed)
        );
        assertEquals("Image widths must match.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject images with different heights")
    void computeMetricShouldRejectDifferentHeights() {
        BufferedImage original = createImage(1, 2, 0xFF000000);
        BufferedImage reconstructed = createImage(1, 1, 0xFF000000);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ImageMetrics.meanAbsoluteError(original, reconstructed)
        );
        assertEquals("Image heights must match.", exception.getMessage());
    }

    private static BufferedImage createImage(int width, int height, int color) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, color);
            }
        }
        return image;
    }
}
