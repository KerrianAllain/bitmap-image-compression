package io.bitmap.tree;

import java.util.Objects;

import io.bitmap.common.Checks;

public final class QuadtreeNode {

    private static final int CHILD_COUNT = 4;

    private final QuadtreeNode[] children;
    private final int color;

    public static QuadtreeNode leaf(int color) {
        return new QuadtreeNode(null, color);
    }

    public static QuadtreeNode node(QuadtreeNode nw, QuadtreeNode ne, QuadtreeNode se, QuadtreeNode sw) {
        return node(new QuadtreeNode[]{nw, ne, se, sw});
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

    public QuadtreeNode child(int index) {
        Checks.require(!isLeaf(), "A leaf has no children.");
        Checks.require(0 <= index && index < CHILD_COUNT, "Invalid child index.");
        return children[index];
    }

    public QuadtreeNode[] children() {
        Checks.require(!isLeaf(), "A leaf has no children.");
        return children.clone();
    }

    public int[] childrenColors() {
        Checks.require(isOverLeaf(), "All children must be leaves.");

        int[] colors = new int[CHILD_COUNT];
        for (int index = 0; index < CHILD_COUNT; index++) {
            colors[index] = children[index].color();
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
        children[0].toString(builder);
        builder.append(" ");
        children[1].toString(builder);
        builder.append(" ");
        children[2].toString(builder);
        builder.append(" ");
        children[3].toString(builder);
        builder.append(")");
    }

    private String colorToHex(int color) {
        return "%06x".formatted(color & 0xFFFFFF);
    }
}
