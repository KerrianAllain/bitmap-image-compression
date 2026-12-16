package io.bitmap.tree;

import java.awt.image.BufferedImage;
import java.util.Objects;

import io.bitmap.common.Checks;
import io.bitmap.model.Quadrant;
import io.bitmap.model.Section;

public final class Quadtree {

    public static QuadtreeNode fromImage(BufferedImage image) {
        Objects.requireNonNull(image, "Image cannot be null.");

        int width = image.getWidth();
        int height = image.getHeight();

        Checks.require(width == height, "Image dimensions must be equal.");
        Checks.require(Integer.bitCount(width) == 1, "Image dimensions must be a power of 2.");

        return fromImage(image, new Section(0, 0, width));
    }

    public static BufferedImage reconstruct(QuadtreeNode root, int size) {
        Objects.requireNonNull(root, "Root cannot be null.");
        Checks.requireValidSize(size);

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        reconstruct(root, new Section(0, 0, size), image);
        return image;
    }

    private static QuadtreeNode fromImage(BufferedImage image, Section section) {
        if (section.isPixel()) {
            return QuadtreeNode.leaf(image.getRGB(section.x(), section.y()));
        }

        QuadtreeNode[] children = new QuadtreeNode[Quadrant.length()];
        for (Quadrant quadrant : Quadrant.values()) {
            children[quadrant.index()] = fromImage(image, section.child(quadrant));
        }

        return areIdenticalLeaves(children)
                ? QuadtreeNode.leaf(children[0].color())
                : QuadtreeNode.node(children);
    }

    private static boolean areIdenticalLeaves(QuadtreeNode[] children) {
        QuadtreeNode first = children[0];
        if (!first.isLeaf()) {
            return false;
        }

        int referenceColor = first.color();
        for (QuadtreeNode child : children) {
            if (!child.isIdentical(referenceColor)) {
                return false;
            }
        }
        return true;
    }

    private static void reconstruct(QuadtreeNode node, Section section, BufferedImage image) {
        if (node.isLeaf()) {
            setSection(image, section, node.color());
            return;
        }

        for (Quadrant quadrant : Quadrant.values()) {
            reconstruct(node.child(quadrant), section.child(quadrant), image);
        }
    }

    private static void setSection(BufferedImage image, Section section, int rgb) {
        for (int y = section.y(); y < section.y() + section.size(); y++) {
            for (int x = section.x(); x < section.x() + section.size(); x++) {
                image.setRGB(x, y, rgb);
            }
        }
    }

    private Quadtree() {
    }
}
