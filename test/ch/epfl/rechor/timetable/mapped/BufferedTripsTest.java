package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BufferedTripsTest {
    public List a = List.of("L1","L70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux","RE33","IR9","TGV 5","M1");
    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    byte[] bytes = hexFormat.parseHex("00 00 00 03 00 01 00 03 00 02 00 04 00 03 00 04 00 04 00 06");
    ByteBuffer b = ByteBuffer.wrap(bytes);
    BufferedTrips z = new BufferedTrips(a,b);
    @Test
    void routeId() {
        assertAll(
                () -> assertEquals(0, z.routeId(0)),
                () -> assertEquals(1, z.routeId(1)),
                () -> assertEquals(2, z.routeId(2)),
                () -> assertEquals(3, z.routeId(3)),
                () -> assertEquals(4, z.routeId(4)));
    }

    @Test
    void destination() {
        assertAll(
                () -> assertEquals("Ins", z.destination(0)),
                () -> assertEquals("Ins", z.destination(1)),
                () -> assertEquals("Lausanne", z.destination(2)),
                () -> assertEquals("Lausanne", z.destination(3)),
                () -> assertEquals("Palézieux", z.destination(4)));
    }

    @Test
    void size() {
        assertEquals(5, z.size());
    }

    @Test
    void throwsWithExample() {
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.destination(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.destination(-10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.destination(10000);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.destination(10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.destination(-7);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.routeId(8);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.routeId(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.routeId(100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.routeId(-10000);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.routeId(-2);
                })
        );
    }
}