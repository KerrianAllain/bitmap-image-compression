package io.bitmap.bit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.bitmap.bit.BitWriter;

class BitWriterTest {

    @Test
    @DisplayName("Should write a single bit")
    void writeBitShouldWriteSingleBit() {
        BitWriter writer = new BitWriter();
        writer.writeBit(1);

        assertArrayEquals(new byte[]{(byte) 0x80}, writer.toByteArray());
        assertEquals(1, writer.bitSize());
    }

    @Test
    @DisplayName("Should reject invalid bits")
    void writeBitShouldRejectInvalidBit() {
        BitWriter writer = new BitWriter();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> writer.writeBit(2)
        );
        assertEquals("Bit must be 0 or 1.", exception.getMessage());
    }

    @Test
    @DisplayName("Should write bits in MSB-first order")
    void writeBitsShouldWriteMostSignificantBitFirst() {
        BitWriter writer = new BitWriter();
        writer.writeBits(0b101, 3);

        assertArrayEquals(new byte[]{(byte) 0b10100000}, writer.toByteArray());
        assertEquals(3, writer.bitSize());
    }

    @Test
    @DisplayName("Should write bits across byte boundaries")
    void writeBitsShouldWriteAcrossBytes() {
        BitWriter writer = new BitWriter();
        writer.writeBits(0b10101010, 8);
        writer.writeBits(0b1100, 4);

        assertArrayEquals(new byte[]{(byte) 0b10101010, (byte) 0b11000000}, writer.toByteArray());
        assertEquals(12, writer.bitSize());
    }

    @Test
    @DisplayName("Should write 32 bits")
    void writeBitsShouldWrite32Bits() {
        BitWriter writer = new BitWriter();
        writer.writeBits(0x89ABCDEF, 32);

        assertArrayEquals(new byte[]{(byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF}, writer.toByteArray());
        assertEquals(32, writer.bitSize());
    }

    @Test
    @DisplayName("Should accept zero bits")
    void writeBitsShouldAcceptZeroCount() {
        BitWriter writer = new BitWriter();
        writer.writeBits(0xFF, 0);

        assertArrayEquals(new byte[0], writer.toByteArray());
        assertEquals(0, writer.bitSize());
    }

    @Test
    @DisplayName("Should reject invalid bit counts")
    void writeBitsShouldRejectInvalidCount() {
        BitWriter writer = new BitWriter();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> writer.writeBits(0, 33)
        );
        assertEquals("Bit count must be within 0..32.", exception.getMessage());
    }

    @Test
    @DisplayName("Should pad the last byte with zeros")
    void toByteArrayShouldPadLastByte() {
        BitWriter writer = new BitWriter();
        writer.writeBits(0b10110, 5);

        assertArrayEquals(new byte[]{(byte) 0b10110000}, writer.toByteArray());
        assertEquals(5, writer.bitSize());
    }

    @Test
    @DisplayName("Should not modify writer state when retrieving bytes")
    void toByteArrayShouldNotModifyWriterState() {
        BitWriter writer = new BitWriter();
        writer.writeBits(0b101, 3);

        byte[] first = writer.toByteArray();
        byte[] second = writer.toByteArray();
        assertArrayEquals(first, second);
        assertEquals(3, writer.bitSize());
    }
}
