package io.bitmap.serialization;

import java.util.Objects;

import io.bitmap.bit.BitReader;
import io.bitmap.bit.BitWriter;
import io.bitmap.common.Checks;
import io.bitmap.model.Quadrant;
import io.bitmap.tree.QuadtreeNode;

public final class QuadtreeSerializer {

    public static SerializedData serialize(QuadtreeNode root) {
        Objects.requireNonNull(root, "Root cannot be null.");

        BitWriter writer = new BitWriter();
        serialize(root, writer);
        return new SerializedData(writer.toByteArray(), writer.bitSize());
    }

    public static QuadtreeNode deserialize(byte[] bytes, long bitSize, int imageSize) {
        Objects.requireNonNull(bytes, "Bytes cannot be null.");
        Checks.requireValidSize(imageSize);

        BitReader reader = new BitReader(bytes, bitSize);
        int maxDepth = Integer.numberOfTrailingZeros(imageSize);

        QuadtreeNode node = deserialize(reader, 0, maxDepth);
        Checks.require(!reader.hasRemaining(), "Unexpected trailing bits.");
        return node;
    }

    private static void serialize(QuadtreeNode root, BitWriter writer) {
        if (root.isLeaf()) {
            writer.writeBit(0);
            writer.writeBits(root.color(), 24);
            return;
        }

        writer.writeBit(1);
        for (Quadrant quadrant : Quadrant.values()) {
            serialize(root.child(quadrant), writer);
        }
    }

    private static QuadtreeNode deserialize(BitReader reader, int depth, int maxDepth) {
        int nodeType = reader.readBit();

        if (nodeType == 0) {
            return QuadtreeNode.leaf(0xFF000000 | reader.readBits(24));
        }

        Checks.require(depth < maxDepth, "Maximum quadtree depth exceeded.");

        QuadtreeNode[] children = new QuadtreeNode[Quadrant.length()];
        for (Quadrant quadrant : Quadrant.values()) {
            children[quadrant.index()] = deserialize(reader, depth + 1, maxDepth);
        }
        return QuadtreeNode.node(children);
    }

    private QuadtreeSerializer() {
    }
}
