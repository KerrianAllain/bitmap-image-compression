package io.bitmap.tree;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.bitmap.model.Quadrant;

class QuadtreeNodeTest {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLACK = 0xFF000000;

    @Test
    @DisplayName("Should create a leaf with its color")
    void leafShouldCreateNodeWithColor() {
        QuadtreeNode node = QuadtreeNode.leaf(WHITE);
        assertTrue(node.isLeaf());
        assertEquals(WHITE, node.color());
    }

    @Test
    @DisplayName("Should create an internal node with four children")
    void nodeShouldCreateInternalNode() {
        QuadtreeNode white = QuadtreeNode.leaf(WHITE);
        QuadtreeNode black = QuadtreeNode.leaf(BLACK);
        QuadtreeNode node = node(white, black, white, black);

        assertFalse(node.isLeaf());
        assertEquals("([ffffff] [000000] [ffffff] [000000])", node.toString());
    }

    @Test
    @DisplayName("Should reject a null children array")
    void nodeShouldRejectNullChildrenArray() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> QuadtreeNode.node(null)
        );
        assertEquals("Children cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an invalid number of children")
    void nodeShouldRejectInvalidChildrenCount() {
        for (int count : new int[]{0, 1, 3, 5}) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> QuadtreeNode.node(new QuadtreeNode[count])
            );
            assertEquals("A node must have exactly 4 children.", exception.getMessage());
        }
    }

    @Test
    @DisplayName("Should reject null elements in the children array")
    void nodeShouldRejectNullChildren() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode[] children = {leaf, null, leaf, leaf};

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> QuadtreeNode.node(children)
        );
        assertEquals("Node cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should copy the input children array")
    void nodeShouldCopyInputChildrenArray() {
        QuadtreeNode white = QuadtreeNode.leaf(WHITE);
        QuadtreeNode[] children = {white, white, white, white};

        QuadtreeNode node = QuadtreeNode.node(children);
        children[0] = QuadtreeNode.leaf(BLACK);
        assertEquals(WHITE, node.child(Quadrant.NW).color());
    }

    @Test
    @DisplayName("Should reject color access on internal nodes")
    void colorShouldRejectInternalNodes() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = node(leaf, leaf, leaf, leaf);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                node::color
        );
        assertEquals("Internal nodes do not have a color.", exception.getMessage());
    }

    @Test
    @DisplayName("Should identify identical leaf colors")
    void isIdenticalShouldCompareLeafColor() {
        QuadtreeNode node = QuadtreeNode.leaf(WHITE);
        assertTrue(node.isIdentical(WHITE));
        assertFalse(node.isIdentical(BLACK));
    }

    @Test
    @DisplayName("Should not identify internal nodes as identical")
    void isIdenticalShouldReturnFalseForInternalNodes() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = node(leaf, leaf, leaf, leaf);
        assertFalse(node.isIdentical(WHITE));
    }

    @Test
    @DisplayName("Should identify leaves as not being overleaves")
    void isOverLeafShouldReturnFalseForLeaf() {
        assertFalse(QuadtreeNode.leaf(WHITE).isOverLeaf());
    }

    @Test
    @DisplayName("Should identify internal nodes with leaf children as overleaves")
    void isOverLeafShouldReturnTrueForOverLeaf() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = node(leaf, leaf, leaf, leaf);
        assertTrue(node.isOverLeaf());
    }

    @Test
    @DisplayName("Should reject internal nodes with internal children as overleaves")
    void isOverLeafShouldReturnFalseForInternalChild() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode internal = node(leaf, leaf, leaf, leaf);
        QuadtreeNode root = node(internal, leaf, leaf, leaf);
        assertFalse(root.isOverLeaf());
    }

    @Test
    @DisplayName("Should reject child access on a leaf")
    void childShouldRejectLeaf() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> leaf.child(Quadrant.NW)
        );
        assertEquals("A leaf has no children.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a null quadrant")
    void childShouldRejectNullQuadrant() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = node(leaf, leaf, leaf, leaf);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> node.child(null)
        );
        assertEquals("Quadrant cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should return children in spatial order")
    void childShouldReturnChildrenInSpatialOrder() {
        QuadtreeNode nw = QuadtreeNode.leaf(0xFF000001);
        QuadtreeNode ne = QuadtreeNode.leaf(0xFF000002);
        QuadtreeNode se = QuadtreeNode.leaf(0xFF000003);
        QuadtreeNode sw = QuadtreeNode.leaf(0xFF000004);
        QuadtreeNode node = node(nw, ne, se, sw);

        assertEquals(nw, node.child(Quadrant.NW));
        assertEquals(ne, node.child(Quadrant.NE));
        assertEquals(se, node.child(Quadrant.SE));
        assertEquals(sw, node.child(Quadrant.SW));
    }

    @Test
    @DisplayName("Should return child colors")
    void childrenColorsShouldReturnColors() {
        QuadtreeNode node = node(
                QuadtreeNode.leaf(0xFF000001),
                QuadtreeNode.leaf(0xFF000002),
                QuadtreeNode.leaf(0xFF000003),
                QuadtreeNode.leaf(0xFF000004)
        );
        assertArrayEquals(new int[]{0xFF000001, 0xFF000002, 0xFF000003, 0xFF000004}, node.childrenColors());
    }

    @Test
    @DisplayName("Should reject child color access when a child is internal")
    void childrenColorsShouldRejectInternalChild() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode internal = node(leaf, leaf, leaf, leaf);
        QuadtreeNode root = node(leaf, internal, leaf, leaf);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                root::childrenColors
        );
        assertEquals("All children must be leaves.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject child color access on a leaf")
    void childrenColorsShouldRejectLeaf() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                leaf::childrenColors
        );
        assertEquals("All children must be leaves.", exception.getMessage());
    }

    @Test
    @DisplayName("Should format leaf colors as hexadecimal")
    void toStringShouldFormatLeafColor() {
        assertEquals("[ffffff]", QuadtreeNode.leaf(WHITE).toString());
        assertEquals("[000000]", QuadtreeNode.leaf(BLACK).toString());
    }

    @Test
    @DisplayName("Should format internal nodes recursively")
    void toStringShouldFormatInternalNodes() {
        QuadtreeNode white = QuadtreeNode.leaf(WHITE);
        QuadtreeNode black = QuadtreeNode.leaf(BLACK);
        QuadtreeNode node = node(white, black, white, black);
        assertEquals("([ffffff] [000000] [ffffff] [000000])", node.toString());
    }

    private static QuadtreeNode node(QuadtreeNode nw, QuadtreeNode ne, QuadtreeNode se, QuadtreeNode sw) {
        return QuadtreeNode.node(new QuadtreeNode[]{nw, ne, se, sw});
    }
}
