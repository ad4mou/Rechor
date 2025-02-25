package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyBits32_24_8Test {

    @Test
    void testPackValidValues() {
        int bits24 = 0xABCDEF;
        int bits8 =  0x12;
        int packed = Bits32_24_8.pack(bits24, bits8);
        assertEquals(0xABCDEF12, packed);
    }

    @Test
    void packInvalidBits24() {
        int bits24 = 0x1000000;
        int bits8 = 0x12;
        assertThrows(IllegalArgumentException.class, () -> Bits32_24_8.pack(bits24, bits8));
    }

    @Test
    void packWithShortBits24(){
        int bits24 = 0xCDEF;
        int bits8 = 0x12;
        assertEquals(0xCDEF12, Bits32_24_8.pack(bits24, bits8));
    }

    @Test
    void packInvalidBits8() {
        int bits24 = 0xABCDEF;
        int bits8 = -128;
        assertThrows(IllegalArgumentException.class, () -> Bits32_24_8.pack(bits24, bits8));
    }

    @Test
    void testUnpack24() {
        int packed = 0xABCDEF12;
        assertEquals(0xABCDEF, Bits32_24_8.unpack24(packed));
    }

    @Test
    void testUnpack8() {
        int packed = 0xABCDEF12;
        assertEquals(0x12, Bits32_24_8.unpack8(packed));
    }
}