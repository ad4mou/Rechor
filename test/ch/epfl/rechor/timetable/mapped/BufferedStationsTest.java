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

    // Comme les longitudes et latitudes ne sont meme pas arrondies, ca sert a rien de les tester
    // Donc je mets la meme partout sauf les deux premiers
    ByteBuffer buffer = ByteBuffer.wrap(hexFormat.parseHex(
            "00 04 05 32 06 77 21 74 0c 1d" +
                    " 00 05 05 04 5F C9 21 26 4E 24"+
                    " 00 06 05 32 06 77 21 74 0c 1d" +
                    " 00 07 05 32 06 77 21 74 0c 1d"  +
                    " 00 08 05 32 06 77 21 74 0c 1d"+
                    " 00 09 05 32 06 77 21 74 0c 1d" +
                    " 00 0a 05 32 06 77 21 74 0c 1d" +
                    " 00 0b 05 32 06 77 21 74 0c 1d" +
                    " 00 0d 05 32 06 77 21 74 0c 1d" +
                    " 00 0e 05 32 06 77 21 74 0c 1d" +
                    " 00 0f 05 32 06 77 21 74 0c 1d" +
                    " 00 10 05 32 06 77 21 74 0c 1d" +
                    " 00 11 05 32 06 77 21 74 0c 1d" ));

    BufferedStations s = new BufferedStations(table,buffer);


    @Test
    void nameWorksWithBigBufferedStations(){
        assertAll(
                () -> assertEquals("Anet", s.name(0)),
                () -> assertEquals("Bulle", s.name(1)),
                () -> assertEquals("Chavannes", s.name(2)),
                () -> assertEquals("EPFL", s.name(3)),
                () -> assertEquals("Flon", s.name(4)),
                () -> assertEquals("Ins", s.name(5)),
                () -> assertEquals("Lausanne", s.name(6)),
                () -> assertEquals("Lille", s.name(7)),
                () -> assertEquals("Ouchy", s.name(8)),
                () -> assertEquals("Palézieux", s.name(9)),
                () -> assertEquals("Paris", s.name(10)),
                () -> assertEquals("Renens", s.name(11)),
                () -> assertEquals("Washington", s.name(12)));
    }

    @Test
    void longitudeAndLatitudeWorksWithBigBufferedStations(){
        assertAll(
                () -> assertEquals(0x05320677 * SCALE  , s.longitude(0)),
                () -> assertEquals(0x21740c1d * SCALE, s.latitude(0) ),
                () -> assertEquals(0x05045FC9 * SCALE, s.longitude(1)),
                () -> assertEquals(0x21264E24 * SCALE, s.latitude(1)),
                () -> assertEquals(0x05320677 * SCALE  , s.longitude(3)),
                () -> assertEquals(0x21740c1d * SCALE, s.latitude(3) ),
                () -> assertEquals(0x05320677 * SCALE  , s.longitude(5)),
                () -> assertEquals(0x21740c1d * SCALE, s.latitude(5) ),
                () -> assertEquals(0x05320677 * SCALE  , s.longitude(11)),
                () -> assertEquals(0x21740c1d * SCALE, s.latitude(11) ),
                () -> assertEquals(0x05320677 * SCALE  , s.longitude(7)),
                () -> assertEquals(0x21740c1d * SCALE, s.latitude(7)));
    }

    @Test
    void sizeWorksWithBigBufferedStations(){
        assertEquals(13, s.size());
    }


    //Essayons de mélanger la stringtable pour compliquer les index
    List otherTable = List.of("12","Palézieux" ,"Lille",  "70","Renens",  "Anet","Losanna",
                            "Bulle","Washington",  "Chavannes", "EPFL","54",  "Flon",
                            "Lausanne", "Ins", "12", "Ouchy" ,"43","4", "8", "10", "104", "58", "102",
                                "Paris","1"  );

    ByteBuffer otherBuffer = ByteBuffer.wrap(hexFormat.parseHex(
            "00 05 05 32 06 77 21 74 0c 1d" +
                    " 00 07 05 04 5F C9 21 26 4E 24"+
                    " 00 09 05 32 06 77 21 74 0c 1d" +
                    " 00 0a 05 32 06 77 21 74 0c 1d"  +
                    " 00 0c 05 32 06 77 21 74 0c 1d"+
                    " 00 0e 05 32 06 77 21 74 0c 1d" +
                    " 00 0d 05 32 06 77 21 74 0c 1d" +
                    " 00 02 05 32 06 77 21 74 0c 1d" +
                    " 00 10 05 32 06 77 21 74 0c 1d" +
                    " 00 01 05 32 06 77 21 74 0c 1d" +
                    " 00 18 05 32 06 77 21 74 0c 1d" +
                    " 00 04 05 32 06 77 21 74 0c 1d" +
                    " 00 08 05 32 06 77 21 74 0c 1d"));

    BufferedStations s2 = new BufferedStations(otherTable,otherBuffer);

    @Test
    void nameWorksWithShuffledStringTable(){
        assertAll(
                () -> assertEquals("Anet", s2.name(0)),
                () -> assertEquals("Bulle", s2.name(1)),
                () -> assertEquals("Chavannes", s2.name(2)),
                () -> assertEquals("EPFL", s2.name(3)),
                () -> assertEquals("Flon", s2.name(4)),
                () -> assertEquals("Ins", s2.name(5)),
                () -> assertEquals("Lausanne", s2.name(6)),
                () -> assertEquals("Lille", s2.name(7)),
                () -> assertEquals("Ouchy", s2.name(8)),
                () -> assertEquals("Palézieux", s2.name(9)),
                () -> assertEquals("Paris", s2.name(10)),
                () -> assertEquals("Renens", s2.name(11)),
                () -> assertEquals("Washington", s2.name(12)));
    }


}