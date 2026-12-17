package io.bitmap.serialization;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SerializedDataTest {

    @Test
    @DisplayName("Should reject null bytes")
    void constructorShouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new SerializedData(null, 0)
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative bit sizes")
    void constructorShouldRejectNegativeBitSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new SerializedData(new byte[1], -1)
        );
        assertEquals("Bit size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject bit sizes exceeding capacity")
    void constructorShouldRejectBitSizeExceedingCapacity() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new SerializedData(new byte[1], 9)
        );
        assertEquals("Bit size exceeds available capacity.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject unnecessary bytes")
    void constructorShouldRejectUnnecessaryBytes() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new SerializedData(new byte[2], 8)
        );
        assertEquals("Byte array length does not match bit size.", exception.getMessage());
    }

    @Test
    @DisplayName("Should preserve bytes and bit size")
    void constructorShouldPreserveData() {
        byte[] bytes = {(byte) 0xAB, (byte) 0xC0};
        SerializedData data = new SerializedData(bytes, 10);

        assertArrayEquals(bytes, data.bytes());
        assertEquals(10, data.bitSize());
    }

    @Test
    @DisplayName("Should make a defensive copy of input bytes")
    void constructorShouldCopyInputBytes() {
        byte[] bytes = {(byte) 0xAB};
        SerializedData data = new SerializedData(bytes, 8);
        bytes[0] = 0;

        assertArrayEquals(new byte[]{(byte) 0xAB}, data.bytes());
    }

    @Test
    @DisplayName("Should return a defensive copy of bytes")
    void bytesShouldReturnDefensiveCopy() {
        SerializedData data = new SerializedData(new byte[]{(byte) 0xAB}, 8);
        byte[] bytes = data.bytes();
        bytes[0] = 0;

        assertArrayEquals(new byte[]{(byte) 0xAB}, data.bytes());
    }

    @Test
    @DisplayName("Should accept empty serialized data")
    void constructorShouldAcceptEmptyData() {
        SerializedData data = new SerializedData(new byte[0], 0);
        assertArrayEquals(new byte[0], data.bytes());
        assertEquals(0, data.bitSize());
    }
}
