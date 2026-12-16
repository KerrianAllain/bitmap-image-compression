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

class PhiCompressionTest {

    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF808080;

    @Test
    @DisplayName("Should reject a null root")
    void compressShouldRejectNullRoot() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> PhiCompression.compress(null, 4, 2)
        );
        assertEquals("Root cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a non-positive phi value")
    void compressShouldRejectNonPositivePhi() {
        for (int phi : new int[]{0, -1}) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> PhiCompression.compress(QuadtreeNode.leaf(BLACK), phi, 2)
            );
            assertEquals("Phi value must be positive.", exception.getMessage());
        }
    }

    @Test
    @DisplayName("Should reject an invalid image size")
    void compressShouldRejectInvalidSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> PhiCompression.compress(QuadtreeNode.leaf(BLACK), 1, 3)
        );
        assertEquals("Size must be a power of 2.", exception.getMessage());
    }

    @Test
    @DisplayName("Should return the original tree when its leaf count is within the target")
    void compressShouldReturnSameTreeWhenLeafCountIsWithinTarget() {
        QuadtreeNode root = overleaf(BLACK, BLACK, BLACK, WHITE);
        QuadtreeNode result = PhiCompression.compress(root, 4, 2);
        assertSame(root, result);
    }

    @Test
    @DisplayName("Should merge the overleaf with the lowest degradation first")
    void compressShouldMergeOverleafWithLowestDegradationFirst() {
        QuadtreeNode lowDegradation = overleaf(GRAY, GRAY, GRAY, GRAY);
        QuadtreeNode highDegradation = overleaf(BLACK, BLACK, BLACK, WHITE);
        QuadtreeNode root = node(
                lowDegradation,
                highDegradation,
                QuadtreeNode.leaf(BLACK),
                QuadtreeNode.leaf(BLACK)
        );
        QuadtreeNode result = PhiCompression.compress(root, 7, 4);

        assertTrue(result.child(Quadrant.NW).isLeaf());
        assertFalse(result.child(Quadrant.NE).isLeaf());
    }

    @Test
    @DisplayName("Should insert a newly created overleaf after merging")
    void compressShouldMergeNewlyCreatedOverleaf() {
        QuadtreeNode first = overleaf(BLACK, BLACK, BLACK, BLACK);
        QuadtreeNode second = overleaf(BLACK, BLACK, BLACK, BLACK);
        QuadtreeNode third = overleaf(BLACK, BLACK, BLACK, BLACK);
        QuadtreeNode fourth = overleaf(BLACK, BLACK, BLACK, BLACK);
        QuadtreeNode root = node(first, second, third, fourth);
        QuadtreeNode result = PhiCompression.compress(root, 1, 4);

        assertTrue(result.isLeaf());
        assertEquals(BLACK, result.color());
    }

    @Test
    @DisplayName("Should stop at the first reachable leaf count below the target")
    void compressShouldStopWhenLeafCountFallsBelowTarget() {
        QuadtreeNode root = node(
                overleaf(BLACK, BLACK, BLACK, WHITE),
                overleaf(GRAY, GRAY, GRAY, GRAY),
                QuadtreeNode.leaf(BLACK),
                QuadtreeNode.leaf(WHITE)
        );
        QuadtreeNode result = PhiCompression.compress(root, 8, 4);

        assertEquals(7, countLeaves(result));
    }

    @Test
    @DisplayName("Should not modify the original tree")
    void compressShouldNotModifyOriginalTree() {
        QuadtreeNode root = node(
                overleaf(BLACK, BLACK, BLACK, WHITE),
                QuadtreeNode.leaf(BLACK),
                QuadtreeNode.leaf(WHITE),
                QuadtreeNode.leaf(GRAY)
        );
        QuadtreeNode result = PhiCompression.compress(root, 4, 4);

        assertNotSame(root, result);
        assertFalse(root.child(Quadrant.NW).isLeaf());
        assertEquals(4, countLeaves(result));
        assertEquals(7, countLeaves(root));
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

    private static int countLeaves(QuadtreeNode node) {
        if (node.isLeaf()) {
            return 1;
        }

        int count = 0;
        for (Quadrant quadrant : Quadrant.values()) {
            count += countLeaves(node.child(quadrant));
        }
        return count;
    }
}
