package io.bitmap.tree;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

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
        QuadtreeNode node = QuadtreeNode.node(white, black, white, black);

        assertFalse(node.isLeaf());
        assertEquals("([ffffff] [000000] [ffffff] [000000])", node.toString());
    }

    @ParameterizedTest(name = "nw={0}, ne={1}, se={2}, sw={3}")
    @MethodSource("provideNullChildrenCombinations")
    @DisplayName("Should reject null children")
    void nodeShouldRejectNullChildren(QuadtreeNode nw, QuadtreeNode ne, QuadtreeNode se, QuadtreeNode sw) {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> QuadtreeNode.node(nw, ne, se, sw)
        );
        assertEquals("Node cannot be null.", exception.getMessage());
    }

    private static Stream<Arguments> provideNullChildrenCombinations() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        return Stream.of(
                Arguments.of(null, leaf, leaf, leaf),
                Arguments.of(leaf, null, leaf, leaf),
                Arguments.of(leaf, leaf, null, leaf),
                Arguments.of(leaf, leaf, leaf, null)
        );
    }

    @Test
    @DisplayName("Should reject null children array")
    void nodeShouldRejectNullChildrenArray() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> QuadtreeNode.node((QuadtreeNode[]) null)
        );
        assertEquals("Children cannot be null.", exception.getMessage());
    }

    @ParameterizedTest(name = "child count={0}")
    @CsvSource({"0", "1", "3", "5"})
    @DisplayName("Should reject an invalid number of children")
    void nodeShouldRejectInvalidChildrenCount(int count) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QuadtreeNode.node(new QuadtreeNode[count])
        );
        assertEquals("A node must have exactly 4 children.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null elements in children array")
    void nodeShouldRejectNullChildrenInArray() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode[] children = {leaf, null, leaf, leaf};

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> QuadtreeNode.node(children)
        );
        assertEquals("Node cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should return a defensive copy of the input children array")
    void nodeShouldCopyInputChildrenArray() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode[] children = {leaf, leaf, leaf, leaf};

        QuadtreeNode node = QuadtreeNode.node(children);
        children[0] = QuadtreeNode.leaf(BLACK);

        assertEquals(WHITE, node.child(0).color());
    }

    @Test
    @DisplayName("Should reject color access on internal nodes")
    void colorShouldRejectInternalNodes() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = QuadtreeNode.node(leaf, leaf, leaf, leaf);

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
        QuadtreeNode node = QuadtreeNode.node(leaf, leaf, leaf, leaf);
        assertFalse(node.isIdentical(WHITE));
    }

    @Test
    @DisplayName("Should identify leaves as not being over-leaves")
    void isOverLeafShouldReturnFalseForLeaf() {
        assertFalse(QuadtreeNode.leaf(WHITE).isOverLeaf());
    }

    @Test
    @DisplayName("Should identify internal nodes with leaf children as over-leaves")
    void isOverLeafShouldReturnTrueForOverLeaf() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = QuadtreeNode.node(leaf, leaf, leaf, leaf);
        assertTrue(node.isOverLeaf());
    }

    @Test
    @DisplayName("Should identify internal nodes with internal children as not being over-leaves")
    void isOverLeafShouldReturnFalseForInternalChild() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode internal = QuadtreeNode.node(leaf, leaf, leaf, leaf);
        QuadtreeNode node = QuadtreeNode.node(internal, leaf, leaf, leaf);
        assertFalse(node.isOverLeaf());
    }

    @ParameterizedTest(name = "index={0}")
    @CsvSource({"0", "1", "2", "3"})
    @DisplayName("Should reject child access on a leaf")
    void childShouldRejectLeaf(int index) {
        QuadtreeNode node = QuadtreeNode.leaf(WHITE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> node.child(index)
        );
        assertEquals("A leaf has no children.", exception.getMessage());
    }

    @ParameterizedTest(name = "index={0}")
    @CsvSource({"-1", "4"})
    @DisplayName("Should reject invalid child indices")
    void childShouldRejectInvalidIndex(int index) {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = QuadtreeNode.node(leaf, leaf, leaf, leaf);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> node.child(index)
        );
        assertEquals("Invalid child index.", exception.getMessage());
    }

    @Test
    @DisplayName("Should return children in spatial order")
    void childrenShouldReturnChildren() {
        QuadtreeNode nw = QuadtreeNode.leaf(0xFF000001);
        QuadtreeNode ne = QuadtreeNode.leaf(0xFF000002);
        QuadtreeNode se = QuadtreeNode.leaf(0xFF000003);
        QuadtreeNode sw = QuadtreeNode.leaf(0xFF000004);
        QuadtreeNode node = QuadtreeNode.node(nw, ne, se, sw);

        assertArrayEquals(new QuadtreeNode[]{nw, ne, se, sw}, node.children());
    }

    @Test
    @DisplayName("Should return a defensive copy of children")
    void childrenShouldReturnDefensiveCopy() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = QuadtreeNode.node(leaf, leaf, leaf, leaf);

        QuadtreeNode[] children = node.children();
        children[0] = QuadtreeNode.leaf(BLACK);

        assertEquals(WHITE, node.child(0).color());
    }

    @Test
    @DisplayName("Should reject children access on a leaf")
    void childrenShouldRejectLeaf() {
        QuadtreeNode node = QuadtreeNode.leaf(WHITE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                node::children
        );
        assertEquals("A leaf has no children.", exception.getMessage());
    }

    @Test
    @DisplayName("Should return child colors")
    void childrenColorsShouldReturnColors() {
        QuadtreeNode node = QuadtreeNode.node(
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
        QuadtreeNode internal = QuadtreeNode.node(leaf, leaf, leaf, leaf);
        QuadtreeNode node = QuadtreeNode.node(leaf, internal, leaf, leaf);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                node::childrenColors
        );
        assertEquals("All children must be leaves.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject child color access on a leaf")
    void childrenColorsShouldRejectLeaf() {
        QuadtreeNode node = QuadtreeNode.leaf(WHITE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                node::childrenColors
        );
        assertEquals("All children must be leaves.", exception.getMessage());
    }

    @Test
    @DisplayName("Should format leaf color as hexadecimal")
    void toStringShouldFormatLeafColor() {
        assertEquals("[ffffff]", QuadtreeNode.leaf(WHITE).toString());
        assertEquals("[000000]", QuadtreeNode.leaf(BLACK).toString());
    }

    @Test
    @DisplayName("Should format internal nodes recursively")
    void toStringShouldFormatInternalNodes() {
        QuadtreeNode white = QuadtreeNode.leaf(WHITE);
        QuadtreeNode black = QuadtreeNode.leaf(BLACK);
        QuadtreeNode node = QuadtreeNode.node(white, black, white, black);
        assertEquals("([ffffff] [000000] [ffffff] [000000])", node.toString());
        assertEquals(white, node.child(0));
        assertEquals(black, node.child(1));
        assertEquals(white, node.child(2));
        assertEquals(black, node.child(3));
    }
}
