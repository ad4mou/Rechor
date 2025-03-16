package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyBufferedTripsTest {
    public List<String> a = List.of("L1","L70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux","RE33","IR9","TGV 5","M1");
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


    /*Big Example
    19 | Renens
    19 | Flon
    2 | Ouchy
    2 | Lausanne
    31 | Venoge
    31 | Renens
    75 | Paris
    75 | Lyon
    0 | Evian
    0 | Ouchy
    5 | Londres
    100 | Washington
    7997 | Venise
    61456 | Paris
     */

    List<String> stringTable = List.of("Londres", "Washington", "Renens", "Lausanne", "Venoge", "Lyon", "Venise", "Ouchy",
                                                    "Flon", "Evian", "Paris");

    BufferedTrips trips = new BufferedTrips(stringTable, ByteBuffer.wrap(hexFormat.parseHex("00 13 00 02 00 13 00 08 00 02 00 07 00 02 " +
            "00 03 00 1f 00 04 00 1f 00 02 00 4b 00 0a 00 4b 00 05 00 00 00 09 00 00 00 07 00 05 00 00 00 64 00 01 1f 3d 00 06 f0 10 00 0a")));

    @Test
    void routeIdWorksWithBigExample() {
        assertAll(
                () -> assertEquals(19, trips.routeId(0)),
                () -> assertEquals(19, trips.routeId(1)),
                () -> assertEquals(2, trips.routeId(2)),
                () -> assertEquals(2, trips.routeId(3)),
                () -> assertEquals(31, trips.routeId(4)),
                () -> assertEquals(31, trips.routeId(5)),
                () -> assertEquals(75, trips.routeId(6)),
                () -> assertEquals(75, trips.routeId(7)),
                () -> assertEquals(0, trips.routeId(8)),
                () -> assertEquals(0, trips.routeId(9)),
                () -> assertEquals(5, trips.routeId(10)),
                () -> assertEquals(100, trips.routeId(11)),
                () -> assertEquals(7997, trips.routeId(12)),
                () -> assertEquals(61456, trips.routeId(13))
        );
    }

    @Test
    void destinationWorksWithBigExample() {
        assertAll(
                () -> assertEquals("Renens", trips.destination(0)),
                () -> assertEquals("Flon", trips.destination(1)),
                () -> assertEquals("Ouchy", trips.destination(2)),
                () -> assertEquals("Lausanne", trips.destination(3)),
                () -> assertEquals("Venoge", trips.destination(4)),
                () -> assertEquals("Renens", trips.destination(5)),
                () -> assertEquals("Paris", trips.destination(6)),
                () -> assertEquals("Lyon", trips.destination(7)),
                () -> assertEquals("Evian", trips.destination(8)),
                () -> assertEquals("Ouchy", trips.destination(9)),
                () -> assertEquals("Londres", trips.destination(10)),
                () -> assertEquals("Washington", trips.destination(11)),
                () -> assertEquals("Venise", trips.destination(12)),
                () -> assertEquals("Paris", trips.destination(13))

        );

    }

    @Test
    void sizeWorksWithBigExample() {
        assertEquals(14, trips.size());
    }

    @Test
    void throwsWithExampleWorksWithBigExample() {
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.destination(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.destination(-100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.destination(10000);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.destination(14);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.destination(-7);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.routeId(14);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.routeId(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.routeId(42);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.routeId(-10000);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    trips.routeId(-2);
                })
        );
    }
}
