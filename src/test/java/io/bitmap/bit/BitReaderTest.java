package io.bitmap.bit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.bitmap.bit.BitReader;

class BitReaderTest {

    @Test
    @DisplayName("Should reject null bytes")
    void constructorShouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new BitReader(null, 0)
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an invalid bit size")
    void constructorShouldRejectInvalidBitSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new BitReader(new byte[1], 9)
        );
        assertEquals("Bit size exceeds available capacity.", exception.getMessage());
    }

    @Test
    @DisplayName("Should read bits in MSB-first order")
    void readBitShouldReadMostSignificantBitFirst() {
        BitReader reader = new BitReader(new byte[]{(byte) 0b10110010}, 8);
        assertEquals(1, reader.readBit());
        assertEquals(0, reader.readBit());
        assertEquals(1, reader.readBit());
        assertEquals(1, reader.readBit());
        assertEquals(0, reader.readBit());
        assertEquals(0, reader.readBit());
        assertEquals(1, reader.readBit());
        assertEquals(0, reader.readBit());
    }

    @Test
    @DisplayName("Should stop at the useful bit size")
    void readBitShouldStopAtBitSize() {
        BitReader reader = new BitReader(new byte[]{(byte) 0b10110010}, 3);
        assertEquals(1, reader.readBit());
        assertEquals(0, reader.readBit());
        assertEquals(1, reader.readBit());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                reader::readBit
        );
        assertEquals("No more bits available.", exception.getMessage());
    }

    @Test
    @DisplayName("Should read bits across byte boundaries")
    void readBitsShouldReadAcrossBytes() {
        BitReader reader = new BitReader(new byte[]{(byte) 0b10101010, (byte) 0b11001100}, 16);
        assertEquals(0b101010101, reader.readBits(9));
        assertEquals(0b1001100, reader.readBits(7));
    }

    @Test
    @DisplayName("Should read 32 bits")
    void readBitsShouldRead32Bits() {
        BitReader reader = new BitReader(new byte[]{(byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF}, 32);
        assertEquals(0x89ABCDEF, reader.readBits(32));
    }

    @Test
    @DisplayName("Should return zero when reading zero bits")
    void readBitsShouldReturnZeroForZeroCount() {
        BitReader reader = new BitReader(new byte[]{(byte) 0xFF}, 8);
        assertEquals(0, reader.readBits(0));
        assertEquals(0xFF, reader.readBits(8));
    }

    @Test
    @DisplayName("Should reject an invalid bit count")
    void readBitsShouldRejectInvalidCount() {
        BitReader reader = new BitReader(new byte[]{0}, 8);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reader.readBits(33)
        );
        assertEquals("Bit count must be within 0..32.", exception.getMessage());
    }

    @Test
    @DisplayName("Should report remaining bits")
    void hasRemainingShouldReportRemainingBits() {
        BitReader reader = new BitReader(new byte[]{(byte) 0xFF}, 2);
        assertTrue(reader.hasRemaining());
        reader.readBits(2);
        assertFalse(reader.hasRemaining());
    }
}
