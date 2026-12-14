package io.bitmap.image;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

import javax.imageio.ImageIO;

import io.bitmap.common.Checks;

public final class ImageFile {

    public static BufferedImage load(Path path) throws IOException {
        Objects.requireNonNull(path, "Path cannot be null.");
        String fileName = path.toString();
        File file = new File(fileName);
        return ImageIO.read(file);
    }

    public static void save(BufferedImage image, Path path) throws IOException {
        Objects.requireNonNull(image, "Image cannot be null.");
        Objects.requireNonNull(path, "Path cannot be null.");
        
        String fileName = path.toString();
        File file = new File(fileName);
        
        boolean write = ImageIO.write(image, getExtension(fileName), file);
        Checks.require(write, "Unsupported extension.");
    }

    private static String getExtension(String fileName) {
        int lastIndexOfDot = fileName.lastIndexOf('.');
        Checks.require(lastIndexOfDot != -1, "No file extension found.");
        return fileName.substring(lastIndexOfDot + 1);
    }

    private ImageFile() {
    }
}
