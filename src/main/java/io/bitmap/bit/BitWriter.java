package io.bitmap.bit;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

import io.bitmap.common.Checks;

public final class BitWriter {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private int currentByte;
    private int bitPosition;

    public void writeBit(int bit) {
        Checks.require(bit == 0 || bit == 1, "Bit must be 0 or 1.");

        currentByte = (currentByte << 1) | bit;
        bitPosition++;

        if (bitPosition == Byte.SIZE) {
            output.write(currentByte);
            currentByte = 0;
            bitPosition = 0;
        }
    }

    public void writeBits(int value, int count) {
        Checks.requireValidBitCount(count);

        for (int i = count - 1; i >= 0; i--) {
            writeBit((value >>> i) & 1);
        }
    }

    public byte[] toByteArray() {
        byte[] bytes = output.toByteArray();

        if (bitPosition == 0) {
            return bytes;
        }

        byte[] result = Arrays.copyOf(bytes, bytes.length + 1);
        result[bytes.length] = (byte) (currentByte << (Byte.SIZE - bitPosition));
        return result;
    }

    public long bitSize() {
        return output.size() * (long) Byte.SIZE + bitPosition;
    }
}
