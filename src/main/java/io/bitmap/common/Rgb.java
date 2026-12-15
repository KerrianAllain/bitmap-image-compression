package io.bitmap.common;

import java.util.Objects;

public final class Rgb {

    private static final int MASK = 0xFF;
    private static final int ALPHA = 0xFF000000;

    private static final double RED_FACTOR = 0.2126;
    private static final double GREEN_FACTOR = 0.7152;
    private static final double BLUE_FACTOR = 0.0722;

    public static int computeAverageColor(int[] colors) {
        Objects.requireNonNull(colors, "Colors cannot be null.");
        Checks.require(colors.length > 0, "Colors cannot be empty.");

        long red = 0;
        long green = 0;
        long blue = 0;

        for (int color : colors) {
            red += red(color);
            green += green(color);
            blue += blue(color);
        }

        int count = colors.length;
        return ALPHA
                | ((int) (red / count) << 16)
                | ((int) (green / count) << 8)
                | ((int) (blue / count));
    }

    public static double computeLuminance(int color) {
        return Rgb.red(color) * RED_FACTOR
                + Rgb.green(color) * GREEN_FACTOR
                + Rgb.blue(color) * BLUE_FACTOR;
    }

    private static int red(int rgb) {
        return (rgb >> 16) & MASK;
    }

    private static int green(int rgb) {
        return (rgb >> 8) & MASK;
    }

    private static int blue(int rgb) {
        return rgb & MASK;
    }

    private Rgb() {
    }
}
