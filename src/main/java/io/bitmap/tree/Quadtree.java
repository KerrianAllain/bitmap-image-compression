package io.bitmap.tree;

import java.awt.image.BufferedImage;
import java.util.Objects;

import io.bitmap.common.Checks;
import io.bitmap.model.Section;

public final class Quadtree {

    public static QuadtreeNode fromImage(BufferedImage image) {
        Objects.requireNonNull(image, "Image cannot be null.");

        int width = image.getWidth();
        int height = image.getHeight();

        Checks.require(width == height, "Image dimensions must be equal.");
        Checks.require(Integer.bitCount(width) == 1, "Image dimensions must be a power of 2.");

        Section section = new Section(0, 0, width);
        return fromImage(image, section);
    }

    private static QuadtreeNode fromImage(BufferedImage image, Section section) {
        if (section.isPixel()) {
            return QuadtreeNode.leaf(image.getRGB(section.x(), section.y()));
        }

        QuadtreeNode nw = fromImage(image, section.nw());
        QuadtreeNode ne = fromImage(image, section.ne());
        QuadtreeNode se = fromImage(image, section.se());
        QuadtreeNode sw = fromImage(image, section.sw());

        if (areIdenticalLeaves(nw, ne, se, sw)) {
            return QuadtreeNode.leaf(nw.color());
        }
        return QuadtreeNode.node(nw, ne, se, sw);
    }

    private static boolean areIdenticalLeaves(QuadtreeNode nw, QuadtreeNode ne, QuadtreeNode se, QuadtreeNode sw) {
        if (!nw.isLeaf()) {
            return false;
        }

        int referenceRgb = nw.color();
        return ne.isIdentical(referenceRgb)
                && se.isIdentical(referenceRgb)
                && sw.isIdentical(referenceRgb);
    }

    private Quadtree() {
    }
}
