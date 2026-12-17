package io.bitmap.bit;

import java.util.Objects;

import io.bitmap.common.Checks;

public final class BitReader {

    private final byte[] bytes;
    private final long bitSize;
    private long bitPosition;

    public BitReader(byte[] bytes, long bitSize) {
        this.bytes = Objects.requireNonNull(bytes, "Bytes cannot be null.").clone();
        Checks.requireValidBitSize(bitSize, bytes.length);
        this.bitSize = bitSize;
    }

    public int readBit() {
        Checks.require(bitPosition < bitSize, "No more bits available.");

        long byteIndex = bitPosition / Byte.SIZE;
        long offset = 7 - bitPosition % Byte.SIZE;

        int bit = (bytes[(int) byteIndex] >>> offset) & 1;
        bitPosition++;
        return bit;
    }

    public int readBits(int count) {
        Checks.requireValidBitCount(count);

        int value = 0;
        for (int i = 0; i < count; i++) {
            value = (value << 1) | readBit();
        }
        return value;
    }

    public boolean hasRemaining() {
        return bitPosition < bitSize;
    }
}
