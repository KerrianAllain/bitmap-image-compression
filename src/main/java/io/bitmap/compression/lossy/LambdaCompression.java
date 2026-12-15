package io.bitmap.compression.lossy;

import java.util.Objects;

import io.bitmap.common.Checks;
import io.bitmap.common.Rgb;
import io.bitmap.tree.QuadtreeNode;

public final class LambdaCompression {

    public static QuadtreeNode compress(QuadtreeNode root, int lambda) {
        Objects.requireNonNull(root, "Root cannot be null.");
        Checks.require(0 <= lambda && lambda < 256,
                "Lambda value must be within 0..255.");
        return compressQuadtree(root, lambda);
    }

    private static QuadtreeNode compressQuadtree(QuadtreeNode node, int lambda) {
        if (node.isLeaf()) {
            return node;
        }

        QuadtreeNode[] children = node.children();
        for (int index = 0; index < children.length; index++) {
            children[index] = compressQuadtree(children[index], lambda);
        }

        QuadtreeNode compressedNode = QuadtreeNode.node(children);
        if (!compressedNode.isOverLeaf()) {
            return compressedNode;
        }

        int[] colors = compressedNode.childrenColors();
        int averageColor = Rgb.computeAverageColor(colors);
        return canMerge(colors, lambda, averageColor)
                ? QuadtreeNode.leaf(averageColor)
                : compressedNode;
    }

    private static boolean canMerge(int[] colors, int lambda, int averageColor) {
        double averageLuminance = Rgb.computeLuminance(averageColor);
        for (int color : colors) {
            if (Math.abs(averageLuminance - Rgb.computeLuminance(color)) > lambda) {
                return false;
            }
        }
        return true;
    }

    private LambdaCompression() {
    }
}
