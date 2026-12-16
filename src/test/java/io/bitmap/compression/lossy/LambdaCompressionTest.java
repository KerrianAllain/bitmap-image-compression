package io.bitmap.compression.lossy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.bitmap.model.Quadrant;
import io.bitmap.tree.QuadtreeNode;

class LambdaCompressionTest {

    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;

    @Test
    @DisplayName("Should reject a null root")
    void compressShouldRejectNullRoot() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> LambdaCompression.compress(null, 128)
        );
        assertEquals("Root cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a negative lambda")
    void compressShouldRejectNegativeLambda() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> LambdaCompression.compress(QuadtreeNode.leaf(BLACK), -1)
        );
        assertEquals("Lambda value must be within 0..255.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a lambda greater than 255")
    void compressShouldRejectLambdaGreaterThan255() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> LambdaCompression.compress(QuadtreeNode.leaf(BLACK), 256)
        );
        assertEquals("Lambda value must be within 0..255.", exception.getMessage());
    }

    @Test
    @DisplayName("Should return the original leaf")
    void compressShouldReturnSameLeaf() {
        QuadtreeNode root = QuadtreeNode.leaf(0xFF123456);
        assertSame(root, LambdaCompression.compress(root, 128));
    }

    @Test
    @DisplayName("Should merge identical children with zero lambda")
    void compressShouldMergeIdenticalChildrenWithZeroLambda() {
        int color = 0xFF123456;
        QuadtreeNode root = overleaf(color, color, color, color);
        QuadtreeNode result = LambdaCompression.compress(root, 0);

        assertTrue(result.isLeaf());
        assertEquals(color, result.color());
    }

    @Test
    @DisplayName("Should not merge children when degradation exceeds lambda")
    void compressShouldNotMergeChildrenWhenDegradationExceedsLambda() {
        QuadtreeNode root = overleaf(BLACK, BLACK, BLACK, WHITE);
        QuadtreeNode result = LambdaCompression.compress(root, 0);
        assertFalse(result.isLeaf());
    }

    @Test
    @DisplayName("Should merge children with maximum lambda")
    void compressShouldMergeChildrenWithMaximumLambda() {
        QuadtreeNode root = overleaf(BLACK, 0xFFFF0000, 0xFF00FF00, 0xFF0000FF);
        QuadtreeNode result = LambdaCompression.compress(root, 255);

        assertTrue(result.isLeaf());
        assertEquals(0xFF3F3F3F, result.color());
    }

    @Test
    @DisplayName("Should merge a parent after compressing its children")
    void compressShouldMergeParentAfterCompressingChildren() {
        int color = 0xFF123456;
        QuadtreeNode nested = overleaf(color, color, color, color);
        QuadtreeNode root = node(nested, QuadtreeNode.leaf(color), QuadtreeNode.leaf(color), QuadtreeNode.leaf(color));
        QuadtreeNode result = LambdaCompression.compress(root, 0);

        assertTrue(result.isLeaf());
        assertEquals(color, result.color());
    }

    @Test
    @DisplayName("Should keep a parent when one of its children cannot be compressed")
    void compressShouldKeepParentWhenChildCannotBeCompressed() {
        QuadtreeNode nested = overleaf(BLACK, BLACK, BLACK, WHITE);
        QuadtreeNode root = node(nested, QuadtreeNode.leaf(BLACK), QuadtreeNode.leaf(BLACK), QuadtreeNode.leaf(BLACK));
        QuadtreeNode result = LambdaCompression.compress(root, 0);

        assertFalse(result.isLeaf());
        assertFalse(result.child(Quadrant.NW).isLeaf());
    }

    @Test
    @DisplayName("Should not modify the original tree")
    void compressShouldNotModifyOriginalTree() {
        int color = 0xFF123456;
        QuadtreeNode root = overleaf(color, color, color, color);
        QuadtreeNode result = LambdaCompression.compress(root, 0);

        assertNotSame(root, result);
        assertFalse(root.isLeaf());

        for (Quadrant quadrant : Quadrant.values()) {
            assertTrue(root.child(quadrant).isLeaf());
            assertEquals(color, root.child(quadrant).color());
        }
    }

    private static QuadtreeNode overleaf(int nw, int ne, int se, int sw) {
        return node(
                QuadtreeNode.leaf(nw),
                QuadtreeNode.leaf(ne),
                QuadtreeNode.leaf(se),
                QuadtreeNode.leaf(sw)
        );
    }

    private static QuadtreeNode node(QuadtreeNode nw, QuadtreeNode ne, QuadtreeNode se, QuadtreeNode sw) {
        return QuadtreeNode.node(new QuadtreeNode[]{nw, ne, se, sw});
    }
}
