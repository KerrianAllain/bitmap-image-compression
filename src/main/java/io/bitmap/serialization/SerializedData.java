package io.bitmap.serialization;

import java.util.Objects;

import io.bitmap.common.Checks;

public record SerializedData(
        byte[] bytes,
        long bitSize
        ) {

    public SerializedData {
        bytes = Objects.requireNonNull(bytes, "Bytes cannot be null.").clone();
        Checks.requireValidBitSize(bitSize, bytes.length);

        long expectedLength = bitSize / Byte.SIZE
                + (bitSize % Byte.SIZE == 0 ? 0 : 1);
        Checks.require(bytes.length == expectedLength,
                "Byte array length does not match bit size.");
    }

    @Override
    public byte[] bytes() {
        return bytes.clone();
    }
}
