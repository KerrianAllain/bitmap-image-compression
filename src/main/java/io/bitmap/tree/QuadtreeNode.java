package io.bitmap.tree;

import java.util.Objects;

import io.bitmap.common.Checks;

public final class QuadtreeNode {

    private final QuadtreeNode[] children;
    private final int color;

    public static QuadtreeNode leaf(int color) {
        return new QuadtreeNode(null, color);
    }

    public static QuadtreeNode node(QuadtreeNode nw, QuadtreeNode ne, QuadtreeNode se, QuadtreeNode sw) {
        QuadtreeNode[] children = {nw, ne, se, sw};
        for (QuadtreeNode child : children) {
            Objects.requireNonNull(child, "Node cannot be null.");
        }
        return new QuadtreeNode(children, 0);
    }

    private QuadtreeNode(QuadtreeNode[] children, int color) {
        this.children = children;
        this.color = color;
    }

    public int color() {
        Checks.require(isLeaf(), "Internal nodes do not have a color.");
        return color;
    }

    public boolean isLeaf() {
        return children == null;
    }

    public boolean isIdentical(int rgb) {
        return isLeaf() && color == rgb;
    }

    public QuadtreeNode child(int index) {
        Checks.require(!isLeaf(), "A leaf has no child.");
        Checks.require(0 <= index && index < 4, "Invalid child index.");
        return children[index];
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
