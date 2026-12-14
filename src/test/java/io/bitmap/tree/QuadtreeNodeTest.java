package io.bitmap.tree;

import java.util.stream.Stream;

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
    @DisplayName("Should not identify internal nodes as identical leaves")
    void isIdenticalShouldReturnFalseForInternalNodes() {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = QuadtreeNode.node(leaf, leaf, leaf, leaf);
        assertFalse(node.isIdentical(WHITE));
    }

    @ParameterizedTest(name = "index={0}")
    @CsvSource({"0", "1", "2", "3"})
    @DisplayName("Should reject a child access on a leaf")
    void shouldRejectAChildAccessOnALeaf(int index) {
        QuadtreeNode node = QuadtreeNode.leaf(WHITE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> node.child(index)
        );
        assertEquals("A leaf has no child.", exception.getMessage());
    }

    @ParameterizedTest(name = "index={0}")
    @CsvSource({"-1", "4"})
    @DisplayName("Should reject an invalid index query")
    void childShouldThrowForInvalidIndex(int index) {
        QuadtreeNode leaf = QuadtreeNode.leaf(WHITE);
        QuadtreeNode node = QuadtreeNode.node(leaf, leaf, leaf, leaf);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> node.child(index)
        );
        assertEquals("Invalid child index.", exception.getMessage());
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

        assertEquals(node.child(0), white);
        assertEquals(node.child(1), black);
        assertEquals(node.child(2), white);
        assertEquals(node.child(3), black);
    }
}
