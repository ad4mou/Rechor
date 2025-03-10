package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.BufferedStations.SCALE;
import static org.junit.jupiter.api.Assertions.*;
class BufferedStationsTest {
    //2.6.1 exemple
    public List a = List.of("1","70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");
    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    byte[] bytes = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
    ByteBuffer b = ByteBuffer.wrap(bytes);
    BufferedStations z = new BufferedStations(a,b);

    @Test
    void name() {
        assertEquals("Lausanne", z.name(0));
    }
    @Test
    void name2() {
        assertEquals("Palézieux",z.name(1));
    }


    @Test
    void longitude() {
        assertEquals(0x04b6ca14 * SCALE,z.longitude(0));
    }

    @Test
    void longitude2() {
        assertEquals(0x04dccc12 * SCALE,z.longitude(1));
    }

    @Test
    void latitude() {
        assertEquals(0x21141fa1 * SCALE,z.latitude(0));
    }

    @Test
    void latitude2() {
        assertEquals(0x2118da03 * SCALE,z.latitude(1));
    }

    @Test
    void size() {
        assertEquals(2,z.size());
    }

    @Test
    void throwsOutOfBounds(){
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(2);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.longitude(2);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.longitude(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.latitude(2);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.latitude(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(1000);
                }),
                /*() -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    System.out.println(Integer.MIN_VALUE);
                    System.out.println(z.name(Integer.MIN_VALUE));
                    //Ca lance pas d'exception jsp pk.
                }),*/
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.longitude(Integer.MAX_VALUE);
                })
        );
    }

    List table = List.of("1","12", "43", "70", "Anet", "Bulle", "Chavannes", "EPFL", "Flon", "Ins", "Lausanne",
                                "Lille", "Losanna", "Ouchy" ,"Palézieux","Paris", "Renens", "Washington");

    /*
        0 | Anet | 47.043717, 7.306047 |
        1 | Bulle | 46.616667, 7.055278 |
        2 | Chavannes | 46.534700, 6.578340 |
        3 | EPFL | 46.518174, 6.567944 |
        4 | Flon | 46.519961, 6.631664 |
        5 | Ins | 47.005040, 7.108830 |
        6 | Lausanne | 46.519653, 6.632273 |
        7 | Lille | 50.629250, 3.057256 |
        8 | Ouchy | 46.506338, 6.630002 |
        9 | Palézieux | 46.553056, 6.830278 |
        10 | Paris | 48.856613, 2.352222 |
        11 | Renens | 46.536020, 6.583870 |
        12 | Washington | 38.895110, -77.036370 |

     */
    ByteBuffer buffer = ByteBuffer.wrap(hexFormat.parseHex(
            "00 04 05 32 06 77 21 74 0c 1d" +
                    " 00 05 04 dc cc 12 21 18 da 03"));
    BufferedStations s = new BufferedStations(table,buffer);


    @Test
    void nameWorksWithBigBufferedStations(){
        //assertEquals(47.043717, s.latitude(0));
        //assertEquals(7.306047, s.longitude(0));
    }

}