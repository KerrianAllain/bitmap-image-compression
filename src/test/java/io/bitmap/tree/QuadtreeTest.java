package io.bitmap.tree;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class QuadtreeTest {

    private static final int TRANSPARENT = 0x00000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLACK = 0xFF000000;
    private static final int GREEN = 0xFF00FF00;
    private static final int RED = 0xFFFF0000;

    @Test
    @DisplayName("Should reject null images")
    void fromImageShouldRejectNullImage() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Quadtree.fromImage(null)
        );
        assertEquals("Image cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject rectangular images")
    void fromImageShouldRejectRectangularImages() {
        BufferedImage image = new BufferedImage(4, 2, BufferedImage.TYPE_INT_ARGB);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Quadtree.fromImage(image)
        );
        assertEquals("Image dimensions must be equal.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject dimensions that are not powers of two")
    void fromImageShouldRejectNonPowerOfTwoDimensions() {
        BufferedImage image = new BufferedImage(3, 3, BufferedImage.TYPE_INT_ARGB);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Quadtree.fromImage(image)
        );
        assertEquals("Image dimensions must be a power of 2.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 4, 8})
    @DisplayName("Should create a single leaf for uniformly colored images")
    void fromImageShouldCreateSingleLeafForUniformImages(int size) {
        BufferedImage image = image(size, WHITE);

        QuadtreeNode root = Quadtree.fromImage(image);
        assertTrue(root.isLeaf());
        assertEquals(WHITE, root.color());
    }

    @Test
    @DisplayName("Should preserve four different quadrants")
    void fromImageShouldPreserveDifferentQuadrants() {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, WHITE);
        image.setRGB(1, 0, BLACK);
        image.setRGB(1, 1, RED);
        image.setRGB(0, 1, GREEN);

        QuadtreeNode root = Quadtree.fromImage(image);
        assertFalse(root.isLeaf());
        assertEquals("([ffffff] [000000] [ff0000] [00ff00])", root.toString());
    }

    @Test
    @DisplayName("Should preserve internal subdivisions")
    void fromImageShouldPreserveInternalSubdivisions() {
        BufferedImage image = image(4, WHITE);
        image.setRGB(0, 0, BLACK);

        QuadtreeNode root = Quadtree.fromImage(image);
        assertFalse(root.isLeaf());
        assertEquals("(([000000] [ffffff] [ffffff] [ffffff]) [ffffff] [ffffff] [ffffff])", root.toString());
    }

    @Test
    @DisplayName("Should merge uniform subregions independently")
    void fromImageShouldMergeUniformSubregions() {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        fill(image, 0, 0, 2, 2, WHITE);
        fill(image, 2, 0, 2, 2, BLACK);
        fill(image, 2, 2, 2, 2, RED);
        fill(image, 0, 2, 2, 2, GREEN);

        QuadtreeNode root = Quadtree.fromImage(image);
        assertFalse(root.isLeaf());
        assertEquals("([ffffff] [000000] [ff0000] [00ff00])", root.toString());
    }

    @Test
    @DisplayName("Should reject null roots")
    void reconstructShouldRejectNullRoot() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Quadtree.reconstruct(null, 4)
        );
        assertEquals("Root cannot be null.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    @DisplayName("Should reject negative reconstruction sizes")
    void reconstructShouldRejectNegativeSizes(int size) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Quadtree.reconstruct(QuadtreeNode.leaf(WHITE), size)
        );
        assertEquals("Size must be positive.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 5})
    @DisplayName("Should reject non-power of two reconstruction sizes")
    void reconstructShouldRejectNonPowerOfTwoSizes(int size) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Quadtree.reconstruct(QuadtreeNode.leaf(WHITE), size)
        );
        assertEquals("Size must be a power of 2.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 4, 8})
    @DisplayName("Should fill the entire image when reconstructing a leaf")
    void reconstructShouldFillImageFromLeaf(int size) {
        BufferedImage reconstructed = Quadtree.reconstruct(QuadtreeNode.leaf(WHITE), size);

        assertEquals(size, reconstructed.getWidth());
        assertEquals(size, reconstructed.getHeight());
        assertImageHasColor(reconstructed, WHITE);
    }

    @Test
    @DisplayName("Should reconstruct four different quadrants")
    void reconstructShouldPreserveDifferentQuadrants() {
        QuadtreeNode root = Quadtree.fromImage(createQuadrantImage());
        BufferedImage reconstructed = Quadtree.reconstruct(root, 2);
        assertImagesEqual(createQuadrantImage(), reconstructed);
    }

    @Test
    @DisplayName("Should reconstruct nested subdivisions")
    void reconstructShouldPreserveInternalSubdivisions() {
        BufferedImage original = image(4, WHITE);
        original.setRGB(0, 0, BLACK);

        QuadtreeNode root = Quadtree.fromImage(original);
        BufferedImage reconstructed = Quadtree.reconstruct(root, 4);
        assertImagesEqual(original, reconstructed);
    }

    @Test
    @DisplayName("Should preserve alpha values during reconstruction")
    void reconstructShouldPreserveAlphaValues() {
        BufferedImage original = image(2, TRANSPARENT);
        original.setRGB(0, 0, 0x80FF0000);
        original.setRGB(1, 0, 0x4000FF00);
        original.setRGB(0, 1, 0xC00000FF);

        QuadtreeNode root = Quadtree.fromImage(original);
        BufferedImage reconstructed = Quadtree.reconstruct(root, 2);
        assertImagesEqual(original, reconstructed);
    }

    @Test
    @DisplayName("Should reconstruct the original image pixel by pixel")
    void reconstructShouldRestoreOriginalImage() {
        BufferedImage original = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                original.setRGB(x, y, (x * 31 << 24) | (x * 20 << 16) | (y * 30 << 8) | (x + y));
            }
        }

        QuadtreeNode root = Quadtree.fromImage(original);
        BufferedImage reconstructed = Quadtree.reconstruct(root, original.getWidth());
        assertImagesEqual(original, reconstructed);
    }

    private static BufferedImage createQuadrantImage() {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, WHITE);
        image.setRGB(1, 0, BLACK);
        image.setRGB(1, 1, RED);
        image.setRGB(0, 1, GREEN);
        return image;
    }

    private static BufferedImage image(int size, int color) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        fill(image, 0, 0, size, size, color);
        return image;
    }

    private static void fill(BufferedImage image, int x, int y, int width, int height, int color) {
        for (int row = y; row < y + height; row++) {
            for (int column = x; column < x + width; column++) {
                image.setRGB(column, row, color);
            }
        }
    }

    private static void assertImageHasColor(BufferedImage image, int expectedColor) {
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                assertEquals(expectedColor, image.getRGB(x, y));
            }
        }
    }

    private static void assertImagesEqual(BufferedImage expected, BufferedImage actual) {
        assertEquals(expected.getWidth(), actual.getWidth());
        assertEquals(expected.getHeight(), actual.getHeight());

        for (int y = 0; y < expected.getHeight(); y++) {
            for (int x = 0; x < expected.getWidth(); x++) {
                assertEquals(expected.getRGB(x, y), actual.getRGB(x, y), "Pixel mismatch at (" + x + ", " + y + ").");
            }
        }
    }
}
