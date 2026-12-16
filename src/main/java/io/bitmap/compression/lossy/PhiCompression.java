package io.bitmap.compression.lossy;

import java.util.Comparator;
import java.util.Objects;
import java.util.PriorityQueue;

import io.bitmap.common.Checks;
import io.bitmap.common.Rgb;
import io.bitmap.model.Overleaf;
import io.bitmap.model.Quadrant;
import io.bitmap.model.Section;
import io.bitmap.tree.QuadtreeNode;

public final class PhiCompression {

    public static QuadtreeNode compress(QuadtreeNode root, int phi, int size) {
        Objects.requireNonNull(root, "Root cannot be null.");
        Checks.require(phi > 0, "Phi value must be positive.");
        Checks.requireValidSize(size);
        return compressQuadtree(root, phi, size);
    }

    private static QuadtreeNode compressQuadtree(QuadtreeNode node, int phi, int size) {
        PriorityQueue<Overleaf> queue = new PriorityQueue<>(
                Comparator.comparingDouble(Overleaf::degradation));

        int leafCount = collectOverleaves(node, new Section(0, 0, size), queue);
        if (leafCount <= phi) {
            return node;
        }

        Section startSection = new Section(0, 0, size);
        while (leafCount > phi && !queue.isEmpty()) {
            node = replaceOverleaf(node, startSection, queue.poll(), queue);
            leafCount -= Quadrant.length() - 1;
        }
        return node;
    }

    private static int collectOverleaves(QuadtreeNode node, Section section, PriorityQueue<Overleaf> queue) {
        if (node.isLeaf()) {
            return 1;
        }

        if (node.isOverLeaf()) {
            queue.offer(determineOverleaf(node, section));
            return Quadrant.length();
        }

        int count = 0;
        for (Quadrant quadrant : Quadrant.values()) {
            count += collectOverleaves(node.child(quadrant), section.child(quadrant), queue);
        }
        return count;
    }

    private static Overleaf determineOverleaf(QuadtreeNode node, Section section) {
        int[] colors = node.childrenColors();
        int averageColor = Rgb.computeAverageColor(colors);
        double degradation = computeDegradation(colors, averageColor);
        return new Overleaf(section, averageColor, degradation);
    }

    private static double computeDegradation(int[] colors, int averageColor) {
        double averageLuminance = Rgb.computeLuminance(averageColor);
        double degradation = 0.0;

        for (int color : colors) {
            double difference = Math.abs(averageLuminance - Rgb.computeLuminance(color));
            degradation = Math.max(degradation, difference);
        }
        return degradation;
    }

    private static QuadtreeNode replaceOverleaf(QuadtreeNode node, Section currentSection, Overleaf overleaf, PriorityQueue<Overleaf> queue) {
        if (currentSection.equals(overleaf.section())) {
            return QuadtreeNode.leaf(overleaf.averageColor());
        }

        QuadtreeNode[] children = new QuadtreeNode[Quadrant.length()];
        for (Quadrant quadrant : Quadrant.values()) {
            Section childSection = currentSection.child(quadrant);
            children[quadrant.index()] = childSection.containsSection(overleaf.section())
                    ? replaceOverleaf(node.child(quadrant), childSection, overleaf, queue)
                    : node.child(quadrant);
        }

        QuadtreeNode replacedNode = QuadtreeNode.node(children);
        if (replacedNode.isOverLeaf()) {
            queue.offer(determineOverleaf(replacedNode, currentSection));
        }
        return replacedNode;
    }

    private PhiCompression() {
    }
}
