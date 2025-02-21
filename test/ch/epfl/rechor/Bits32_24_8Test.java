package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Bits32_24_8Test {

    @Test
    void pack() {
        int a = 8725087;
        int b = 174;
        String expected = "100001010010001001011111"+"10101110";
        assertEquals(expected, Bits32_24_8.pack(a, b));
    }

    @Test
    void unpack24() {
    }

    @Test
    void unpack8() {
    }
}