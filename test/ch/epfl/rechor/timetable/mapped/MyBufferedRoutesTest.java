package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyBufferedRoutesTest {
    public List a = List.of("L1","L70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux","RE33","IR9","TGV 5","M1");
    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    byte[] bytes = hexFormat.parseHex("00 00 03 00 01 03 00 07 02 00 08 02 00 09 02 00 0A 01");
    ByteBuffer b = ByteBuffer.wrap(bytes);
    BufferedRoutes z = new BufferedRoutes(a,b);

    @Test
    void vehicle() {
        assertAll(
                () -> assertEquals(Vehicle.BUS, z.vehicle(0)),
                () -> assertEquals(Vehicle.BUS, z.vehicle(1)),
                () -> assertEquals(Vehicle.TRAIN, z.vehicle(2)),
                () -> assertEquals(Vehicle.TRAIN, z.vehicle(3)),
                () -> assertEquals(Vehicle.TRAIN, z.vehicle(4)),
                () -> assertEquals(Vehicle.METRO, z.vehicle(5)));
    }

    @Test
    void name() {
        assertAll(
                () -> assertEquals("L1", z.name(0)),
                () -> assertEquals("L70", z.name(1)),
                () -> assertEquals("RE33", z.name(2)),
                () -> assertEquals("IR9", z.name(3)),
                () -> assertEquals("TGV 5", z.name(4)),
                () -> assertEquals("M1", z.name(5)));
    }

    @Test
    void size() {
        assertEquals(6, z.size());
    }

    @Test
    void throwsWithExample() {
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(-10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(10000);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.name(-7);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.vehicle(8);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.vehicle(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.vehicle(100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.vehicle(-10000);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    z.vehicle(-2);
                })
        );
    }
}