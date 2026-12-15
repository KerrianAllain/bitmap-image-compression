package io.bitmap.compression.lossy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import io.bitmap.tree.QuadtreeNode;

class LambdaCompressionTest {

    @Test
    void compressShouldThrowWhenRootIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> LambdaCompression.compress(null, 128)
        );
        assertEquals("Root cannot be null.", exception.getMessage());
    }

    @Test
    void compressShouldThrowWhenLambdaIsNegative() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> LambdaCompression.compress(QuadtreeNode.leaf(0xFF000000), -1)
        );
        assertEquals("Lambda value must be within 0..255.", exception.getMessage());
    }

    @Test
    void compressShouldThrowWhenLambdaIsGreaterThan255() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> LambdaCompression.compress(QuadtreeNode.leaf(0xFF000000), 256)
        );
        assertEquals("Lambda value must be within 0..255.", exception.getMessage());
    }

    @Test
    void compressShouldReturnSameLeaf() {
        QuadtreeNode root = QuadtreeNode.leaf(0xFF123456);
        QuadtreeNode result = LambdaCompression.compress(root, 128);
        assertSame(root, result);
    }

    @Test
    void compressShouldMergeIdenticalChildrenWithZeroLambda() {
        int color = 0xFF123456;
        QuadtreeNode root = QuadtreeNode.node(
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color)
        );
        QuadtreeNode result = LambdaCompression.compress(root, 0);

        assertTrue(result.isLeaf());
        assertEquals(color, result.color());
    }

    @Test
    void compressShouldNotMergeChildrenWhenDegradationExceedsLambda() {
        QuadtreeNode root = QuadtreeNode.node(
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFFFFFFFF)
        );
        QuadtreeNode result = LambdaCompression.compress(root, 0);
        assertFalse(result.isLeaf());
    }

    @Test
    void compressShouldMergeChildrenWithMaximumLambda() {
        QuadtreeNode root = QuadtreeNode.node(
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFFFF0000),
                QuadtreeNode.leaf(0xFF00FF00),
                QuadtreeNode.leaf(0xFF0000FF)
        );
        QuadtreeNode result = LambdaCompression.compress(root, 255);

        assertTrue(result.isLeaf());
        assertEquals(0xFF3F3F3F, result.color());
    }

    @Test
    void compressShouldMergeParentAfterCompressingChildren() {
        int color = 0xFF123456;

        QuadtreeNode nested = QuadtreeNode.node(
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color)
        );
        QuadtreeNode root = QuadtreeNode.node(
                nested,
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color)
        );
        QuadtreeNode result = LambdaCompression.compress(root, 0);

        assertTrue(result.isLeaf());
        assertEquals(color, result.color());
    }

    @Test
    void compressShouldKeepParentWhenChildCannotBeCompressed() {
        QuadtreeNode nested = QuadtreeNode.node(
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFFFFFFFF)
        );
        QuadtreeNode root = QuadtreeNode.node(
                nested,
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFF000000),
                QuadtreeNode.leaf(0xFF000000)
        );
        QuadtreeNode result = LambdaCompression.compress(root, 0);

        assertFalse(result.isLeaf());
        assertFalse(result.child(0).isLeaf());
    }

    @Test
    void compressShouldNotModifyOriginalTree() {
        int color = 0xFF123456;
        QuadtreeNode root = QuadtreeNode.node(
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color),
                QuadtreeNode.leaf(color)
        );
        QuadtreeNode result = LambdaCompression.compress(root, 0);

        assertNotSame(root, result);
        assertFalse(root.isLeaf());

        for (int index = 0; index < 4; index++) {
            assertTrue(root.child(index).isLeaf());
            assertEquals(color, root.child(index).color());
        }
    }
}
