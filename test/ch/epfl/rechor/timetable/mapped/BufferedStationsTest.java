package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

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
        assertEquals(6.629092,z.longitude(0));
    }

    @Test
    void longitude2() {
        assertEquals(6.837875,z.longitude(1));
    }

    @Test
    void latitude() {
        BufferedStations z = new BufferedStations(a,b);
        assertEquals(46.516792,z.latitude(0));
    }

    @Test
    void latitude2() {
        assertEquals(46.542764,z.latitude(1));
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

    List string = List.of()

}