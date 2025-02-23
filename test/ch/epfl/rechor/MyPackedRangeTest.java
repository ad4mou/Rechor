package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyPackedRangeTest {

    @Test
    void testPackValidValues() {
        int start = 16;
        int end = 32;
        int packed = PackedRange.pack(start, end);
        assertEquals(0b1000000001111, packed, "Le résultat empaqueté est incorrect");
    }

    @Test
    void testPackInvalidStart() {
        int start = 0x1000000; // Dépassement des 24 bits
        int end = start + 5;
        assertThrows(IllegalArgumentException.class, () -> PackedRange.pack(start, end), "Devrait lever une exception pour start invalide");
    }

    @Test
    void testPackInvalidLength() {
        int start = 0xABCDE;
        int end = start + 300;
        assertThrows(IllegalArgumentException.class, () -> PackedRange.pack(start, end), "Devrait lever une exception pour une longueur invalide");
    }

    @Test
    void testLength() {
        int packed = PackedRange.pack(0xABCDE, 0xABCDF);
        assertEquals(0xABCDF - 0xABCDE, PackedRange.length(packed), "La longueur de l'intervalle est incorrecte");
    }

    @Test
    void testStartInclusive() {
        int packed = PackedRange.pack(0xABCDE, 0xABCDF);
        assertEquals(0xABCDE, PackedRange.startInclusive(packed), "La borne inférieure est incorrecte");
    }

    @Test
    void testEndExclusive() {
        int packed = PackedRange.pack(0xABCDE, 0xABCDF);
        assertEquals(0xABCDF, PackedRange.endExclusive(packed), "La borne supérieure est incorrecte");
    }

}