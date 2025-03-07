package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
class BufferedStationsTest {
    //2.6.1 oigine exemple
    public List a = List.of("1","70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");
    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    byte[] bytes = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
    ByteBuffer b = ByteBuffer.wrap(bytes);
    @Test
    void name() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        BufferedStations z = new BufferedStations(a,b);
        assertEquals("Lausanne",z.name(0));
    }
    @Test
    void name2() {

        BufferedStations z = new BufferedStations(a,b);
        assertEquals("Palézieux",z.name(1));
    }


    @Test
    void longitude() {
        BufferedStations z = new BufferedStations(a,b);
        assertEquals(6.629092,z.longitude(0));
    }

    @Test
    void longitude2() {
        BufferedStations z = new BufferedStations(a,b);
        assertEquals(6.837875,z.longitude(1));
    }

    @Test
    void latitude() {
        BufferedStations z = new BufferedStations(a,b);
        assertEquals(46.516792,z.latitude(0));
    }

    @Test
    void latitude2() {
        BufferedStations z = new BufferedStations(a,b);
        assertEquals(46.542764,z.latitude(1));
    }

    @Test
    void size() {
        BufferedStations z = new BufferedStations(a,b);
        assertEquals(2,z.size());
    }
}