package io.bitmap.image;

import java.awt.image.BufferedImage;
import java.util.Objects;

import io.bitmap.common.Checks;
import io.bitmap.common.Rgb;

public final class ImageMetrics {

    private static final double MAX = 255;

    @FunctionalInterface
    private interface PixelMetric {

        long compute(int originalRgb, int reconstructedRgb);
    }

    public static double meanSquaredError(BufferedImage original, BufferedImage reconstructed) {
        return computeMetric(original, reconstructed, ImageMetrics::computeMseContribution);
    }

    public static double peakSignalToNoiseRatio(BufferedImage original, BufferedImage reconstructed) {
        return peakSignalToNoiseRatio(meanSquaredError(original, reconstructed));
    }

    public static double peakSignalToNoiseRatio(double mse) {
        Checks.require(Double.isFinite(mse) && mse >= 0, "MSE must be finite and non-negative.");
        return mse == 0 ? Double.POSITIVE_INFINITY : 10 * Math.log10(MAX * MAX / mse);
    }

    public static double meanAbsoluteError(BufferedImage original, BufferedImage reconstructed) {
        return computeMetric(original, reconstructed, ImageMetrics::computeMaeContribution);
    }

    private static void requireValidImages(BufferedImage original, BufferedImage reconstructed) {
        Objects.requireNonNull(original, "Original image cannot be null.");
        Objects.requireNonNull(reconstructed, "Reconstructed image cannot be null.");
        Checks.require(original.getWidth() == reconstructed.getWidth(), "Image widths must match.");
        Checks.require(original.getHeight() == reconstructed.getHeight(), "Image heights must match.");
    }

    private static double computeMetric(BufferedImage original, BufferedImage reconstructed, PixelMetric metric) {
        requireValidImages(original, reconstructed);

        long sum = 0;
        for (int y = 0; y < original.getHeight(); y++) {
            for (int x = 0; x < original.getWidth(); x++) {
                sum += metric.compute(original.getRGB(x, y), reconstructed.getRGB(x, y));
            }
        }
        return (double) sum / sampleCount(original);
    }

    private static long computeMseContribution(int originalRgb, int reconstructedRgb) {
        int redDifference = Rgb.red(originalRgb) - Rgb.red(reconstructedRgb);
        int greenDifference = Rgb.green(originalRgb) - Rgb.green(reconstructedRgb);
        int blueDifference = Rgb.blue(originalRgb) - Rgb.blue(reconstructedRgb);
        return (long) redDifference * redDifference
                + (long) greenDifference * greenDifference
                + (long) blueDifference * blueDifference;
    }

    private static long computeMaeContribution(int originalRgb, int reconstructedRgb) {
        int redDifference = Math.abs(Rgb.red(originalRgb) - Rgb.red(reconstructedRgb));
        int greenDifference = Math.abs(Rgb.green(originalRgb) - Rgb.green(reconstructedRgb));
        int blueDifference = Math.abs(Rgb.blue(originalRgb) - Rgb.blue(reconstructedRgb));
        return (redDifference + greenDifference + blueDifference);
    }

    private static long sampleCount(BufferedImage image) {
        return (long) image.getWidth() * image.getHeight() * 3;
    }

    private ImageMetrics() {
    }
}
