package io.bitmap.serialization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.bitmap.model.Quadrant;
import io.bitmap.tree.QuadtreeNode;

class QuadtreeSerializerTest {

    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF0000;
    private static final int GREEN = 0xFF00FF00;
    private static final int BLUE = 0xFF0000FF;

    @Test
    @DisplayName("Should reject a null root")
    void serializeShouldRejectNullRoot() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> QuadtreeSerializer.serialize(null)
        );
        assertEquals("Root cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should serialize a leaf")
    void serializeShouldSerializeLeaf() {
        SerializedData data = QuadtreeSerializer.serialize(QuadtreeNode.leaf(RED));

        assertEquals(25, data.bitSize());
        assertEquals(4, data.bytes().length);
    }

    @Test
    @DisplayName("Should reject null bytes")
    void deserializeShouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> QuadtreeSerializer.deserialize(null, 0, 0)
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should deserialize a leaf")
    void deserializeShouldDeserializeLeaf() {
        QuadtreeNode original = QuadtreeNode.leaf(RED);
        SerializedData data = QuadtreeSerializer.serialize(original);

        QuadtreeNode reconstructed = QuadtreeSerializer.deserialize(data.bytes(), data.bitSize(), 1);
        assertNodeEquals(original, reconstructed);
    }

    @Test
    @DisplayName("Should serialize and deserialize an internal node")
    void serializeShouldHandleInternalNode() {
        QuadtreeNode original = QuadtreeNode.node(new QuadtreeNode[]{
            QuadtreeNode.leaf(RED),
            QuadtreeNode.leaf(GREEN),
            QuadtreeNode.leaf(BLUE),
            QuadtreeNode.leaf(WHITE)
        });

        SerializedData data = QuadtreeSerializer.serialize(original);
        QuadtreeNode reconstructed = QuadtreeSerializer.deserialize(data.bytes(), data.bitSize(), 8);
        assertNodeEquals(original, reconstructed);
    }

    @Test
    @DisplayName("Should serialize and deserialize a mixed tree")
    void serializeShouldHandleMixedTree() {
        QuadtreeNode nestedNode = QuadtreeNode.node(new QuadtreeNode[]{
            QuadtreeNode.leaf(BLACK),
            QuadtreeNode.leaf(WHITE),
            QuadtreeNode.leaf(RED),
            QuadtreeNode.leaf(GREEN)
        });

        QuadtreeNode original = QuadtreeNode.node(new QuadtreeNode[]{
            nestedNode,
            QuadtreeNode.leaf(BLUE),
            QuadtreeNode.leaf(WHITE),
            QuadtreeNode.leaf(BLACK)
        });

        SerializedData data = QuadtreeSerializer.serialize(original);
        QuadtreeNode reconstructed = QuadtreeSerializer.deserialize(data.bytes(), data.bitSize(), 8);
        assertNodeEquals(original, reconstructed);
    }

    @Test
    @DisplayName("Should reject truncated serialized data")
    void deserializeShouldRejectTruncatedData() {
        SerializedData data = QuadtreeSerializer.serialize(QuadtreeNode.leaf(RED));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QuadtreeSerializer.deserialize(data.bytes(), data.bitSize() - 1, 1)
        );
        assertEquals("No more bits available.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject trailing bits")
    void deserializeShouldRejectTrailingBits() {
        SerializedData data = QuadtreeSerializer.serialize(QuadtreeNode.leaf(RED));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QuadtreeSerializer.deserialize(data.bytes(), data.bitSize() + 1, 1)
        );
        assertEquals("Unexpected trailing bits.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an invalid image size")
    void deserializeShouldRejectInvalidImageSize() {
        byte[] bytes = {0};

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QuadtreeSerializer.deserialize(bytes, 1, 3)
        );
        assertEquals("Size must be a power of 2.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a non-positive image size")
    void deserializeShouldRejectNonPositiveImageSize() {
        byte[] bytes = {0};

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QuadtreeSerializer.deserialize(bytes, 1, 0)
        );
        assertEquals("Size must be positive.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an internal node at maximum depth")
    void deserializeShouldRejectInternalNodeAtMaximumDepth() {
        byte[] bytes = {(byte) 0b11000000};

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QuadtreeSerializer.deserialize(bytes, 2, 2)
        );
        assertEquals("Maximum quadtree depth exceeded.", exception.getMessage());
    }

    @Test
    @DisplayName("Should accept a leaf for a one-pixel image")
    void deserializeShouldAcceptLeafForSinglePixelImage() {
        QuadtreeNode original = QuadtreeNode.leaf(RED);
        SerializedData data = QuadtreeSerializer.serialize(original);

        QuadtreeNode reconstructed = QuadtreeSerializer.deserialize(
                data.bytes(),
                data.bitSize(),
                1
        );
        assertNodeEquals(original, reconstructed);
    }

    @Test
    @DisplayName("Should accept an internal node for a two-pixel image")
    void deserializeShouldAcceptInternalNodeForTwoPixelImage() {
        QuadtreeNode original = QuadtreeNode.node(new QuadtreeNode[]{
            QuadtreeNode.leaf(RED),
            QuadtreeNode.leaf(GREEN),
            QuadtreeNode.leaf(BLUE),
            QuadtreeNode.leaf(WHITE)
        });
        SerializedData data = QuadtreeSerializer.serialize(original);

        QuadtreeNode reconstructed = QuadtreeSerializer.deserialize(
                data.bytes(),
                data.bitSize(),
                2
        );
        assertNodeEquals(original, reconstructed);
    }

    private static void assertNodeEquals(QuadtreeNode expected, QuadtreeNode actual) {
        assertEquals(expected.isLeaf(), actual.isLeaf());
        if (expected.isLeaf()) {
            assertEquals(expected.color(), actual.color());
            return;
        }

        for (Quadrant quadrant : Quadrant.values()) {
            assertNodeEquals(expected.child(quadrant), actual.child(quadrant));
        }
    }
}
