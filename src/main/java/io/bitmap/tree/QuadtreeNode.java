package io.bitmap.tree;

import java.util.Objects;

import io.bitmap.common.Checks;
import io.bitmap.model.Quadrant;

public final class QuadtreeNode {

    private static final int CHILD_COUNT = Quadrant.length();

    private final QuadtreeNode[] children;
    private final int color;

    public static QuadtreeNode leaf(int color) {
        return new QuadtreeNode(null, color);
    }

    public static QuadtreeNode node(QuadtreeNode[] children) {
        Objects.requireNonNull(children, "Children cannot be null.");
        Checks.require(children.length == CHILD_COUNT, "A node must have exactly " + CHILD_COUNT + " children.");

        for (QuadtreeNode child : children) {
            Objects.requireNonNull(child, "Node cannot be null.");
        }
        return new QuadtreeNode(children, 0);
    }

    private QuadtreeNode(QuadtreeNode[] children, int color) {
        this.children = children == null ? null : children.clone();
        this.color = color;
    }

    public int color() {
        Checks.require(isLeaf(), "Internal nodes do not have a color.");
        return color;
    }

    public boolean isLeaf() {
        return children == null;
    }

    public boolean isOverLeaf() {
        if (isLeaf()) {
            return false;
        }

        for (QuadtreeNode child : children) {
            if (!child.isLeaf()) {
                return false;
            }
        }
        return true;
    }

    public boolean isIdentical(int rgb) {
        return isLeaf() && color == rgb;
    }

    public QuadtreeNode child(Quadrant quadrant) {
        Objects.requireNonNull(quadrant, "Quadrant cannot be null.");
        Checks.require(!isLeaf(), "A leaf has no children.");
        return children[quadrant.index()];
    }

    public int[] childrenColors() {
        Checks.require(isOverLeaf(), "All children must be leaves.");

        int[] colors = new int[CHILD_COUNT];
        for (Quadrant quadrant : Quadrant.values()) {
            colors[quadrant.index()] = children[quadrant.index()].color();
        }
        return colors;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        toString(builder);
        return builder.toString();
    }

    private void toString(StringBuilder builder) {
        if (isLeaf()) {
            builder.append("[").append(colorToHex(color)).append("]");
            return;
        }

        builder.append("(");
        for (Quadrant quadrant : Quadrant.values()) {
            if (quadrant != Quadrant.NW) {
                builder.append(" ");
            }
            children[quadrant.index()].toString(builder);
        }
        builder.append(")");
    }

    private static String colorToHex(int color) {
        return "%06x".formatted(color & 0xFFFFFF);
    }
}
