package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyBits32_24_8Test {

    @Test
    void testPackValidValues() {
        int bits24 = 0xABCDEF;
        int bits8 = 0x12;
        int packed = Bits32_24_8.pack(bits24, bits8);
        assertEquals(0xABCDEF12, packed, "Le résultat empaqueté est incorrect");
    }

    @Test
    void testPackInvalidBits24() {
        int bits24 = 0x1000000;
        int bits8 = 0x12;
        assertThrows(IllegalArgumentException.class, () -> Bits32_24_8.pack(bits24, bits8), "Devrait lever une exception pour bits24 invalide");
    }

    @Test
    void testPackInvalidBits8() {
        int bits24 = 0xABCDEF;
        int bits8 = 0x1FF;
        assertThrows(IllegalArgumentException.class, () -> Bits32_24_8.pack(bits24, bits8), "Devrait lever une exception pour bits8 invalide");
    }

    @Test
    void testUnpack24() {
        int packed = 0xABCDEF12;
        assertEquals(0xABCDEF, Bits32_24_8.unpack24(packed), "Les 24 bits de poids fort sont incorrects");
    }

    @Test
    void testUnpack8() {
        int packed = 0xABCDEF12;
        assertEquals(0x12, Bits32_24_8.unpack8(packed), "Les 8 bits de poids faible sont incorrects");
    }
}