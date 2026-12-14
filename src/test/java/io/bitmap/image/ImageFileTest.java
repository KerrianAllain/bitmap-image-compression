package io.bitmap.image;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImageFileTest {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLACK = 0xFF000000;

    @TempDir
    Path temporaryDirectory;

    @Test
    void loadShouldRejectNullPath() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> ImageFile.load(null)
        );
        assertEquals("Path cannot be null.", exception.getMessage());
    }

    @Test
    void loadShouldReadImage() throws IOException {
        Path path = temporaryDirectory.resolve("image.png");
        BufferedImage original = createImage();
        ImageIO.write(original, "png", path.toFile());
        BufferedImage loaded = ImageFile.load(path);
        assertImagesEqual(original, loaded);
    }

    @Test
    void loadShouldThrowIOExceptionWhenFileDoesNotExist() {
        Path path = temporaryDirectory.resolve("missing.png");
        IOException exception = assertThrows(IOException.class, () -> ImageFile.load(path));
        assertEquals("Can't read input file!", exception.getMessage());
    }

    @Test
    void loadShouldReturnNullWhenFileIsNotAnImage() throws IOException {
        Path path = temporaryDirectory.resolve("invalid.png");
        Files.writeString(path, "Not an image.");
        assertNull(ImageFile.load(path));
    }

    @Test
    void saveShouldWriteImage() throws IOException {
        Path path = temporaryDirectory.resolve("image.png");
        BufferedImage original = createImage();
        ImageFile.save(original, path);
        assertImagesEqual(original, ImageIO.read(path.toFile()));
    }

    @Test
    void saveShouldRejectNullImage() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> ImageFile.save(null, temporaryDirectory.resolve("image.png"))
        );
        assertEquals("Image cannot be null.", exception.getMessage());
    }

    @Test
    void saveShouldRejectNullPath() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> ImageFile.save(createImage(), null)
        );
        assertEquals("Path cannot be null.", exception.getMessage());
    }

    @Test
    void saveShouldThrowWhenFileExtensionIsMissing() {
        Path path = temporaryDirectory.resolve("image");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ImageFile.save(createImage(), path)
        );
        assertEquals("No file extension found.", exception.getMessage());
    }

    @Test
    void saveShouldThrowWhenExtensionIsUnsupported() {
        Path path = temporaryDirectory.resolve("image.invalid");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ImageFile.save(createImage(), path)
        );
        assertEquals("Unsupported extension.", exception.getMessage());
    }

    private static BufferedImage createImage() {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, WHITE);
        image.setRGB(1, 0, BLACK);
        image.setRGB(0, 1, BLACK);
        image.setRGB(1, 1, WHITE);
        return image;
    }

    private static void assertImagesEqual(BufferedImage expected, BufferedImage actual) {
        assertEquals(expected.getWidth(), actual.getWidth());
        assertEquals(expected.getHeight(), actual.getHeight());

        for (int y = 0; y < expected.getHeight(); y++) {
            for (int x = 0; x < expected.getWidth(); x++) {
                assertEquals(expected.getRGB(x, y), actual.getRGB(x, y), "Different pixel at (" + x + ", " + y + ").");
            }
        }
    }
}
