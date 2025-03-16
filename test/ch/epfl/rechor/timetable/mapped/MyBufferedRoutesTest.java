package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyBufferedRoutesTest {
    public List<String> a = List.of("L1", "L70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux", "RE33", "IR9", "TGV 5", "M1");
    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    byte[] bytes = hexFormat.parseHex("00 00 03 00 01 03 00 07 02 00 08 02 00 09 02 00 0A 01");
    ByteBuffer b = ByteBuffer.wrap(bytes);
    BufferedRoutes z = new BufferedRoutes(a, b);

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

    /*Big Example

    métro m1
    bus 31
    métro m2
    train r35
    ferry titanic
    Tram T18
    train sbb
    bus 307
    FUNICULAR f3
    AERIAL_LIFT al2
    bus 1
    metro m4
    train R6
    bus 13
    metro 299
     */
    List<String> stringTable = List.of("307", "13", "f3", "al2", "m2", "299", "T18", "m4", "1", "31", "R6", "sbb",
            "titanic", "r35", "m1");
    BufferedRoutes br = new BufferedRoutes(stringTable, ByteBuffer.wrap(hexFormat.parseHex("00 0e 01 00 09 03 00 04 01 00 0d 02 00 0c 04 00" +
            " 06 00 00 0b 02 00 00 03 00 02 06 00 03 05 00 08 03 00 07 01 00 0a 02 00 01 03 00 05 01")));

    @Test
    void vehicleWorksWithBigExample() {
        assertAll(
                () -> assertEquals(Vehicle.METRO, br.vehicle(0)),
                () -> assertEquals(Vehicle.BUS, br.vehicle(1)),
                () -> assertEquals(Vehicle.METRO, br.vehicle(2)),
                () -> assertEquals(Vehicle.TRAIN, br.vehicle(3)),
                () -> assertEquals(Vehicle.FERRY, br.vehicle(4)),
                () -> assertEquals(Vehicle.TRAM, br.vehicle(5)),
                () -> assertEquals(Vehicle.TRAIN, br.vehicle(6)),
                () -> assertEquals(Vehicle.BUS, br.vehicle(7)),
                () -> assertEquals(Vehicle.FUNICULAR, br.vehicle(8)),
                () -> assertEquals(Vehicle.AERIAL_LIFT, br.vehicle(9)),
                () -> assertEquals(Vehicle.BUS, br.vehicle(10)),
                () -> assertEquals(Vehicle.METRO, br.vehicle(11)),
                () -> assertEquals(Vehicle.TRAIN, br.vehicle(12)),
                () -> assertEquals(Vehicle.BUS, br.vehicle(13)),
                () -> assertEquals(Vehicle.METRO, br.vehicle(14))
        );
    }

    @Test
    void nameWorksWithBigExample() {
        assertAll(
                () -> assertEquals("m1", br.name(0)),
                () -> assertEquals("31", br.name(1)),
                () -> assertEquals("m2", br.name(2)),
                () -> assertEquals("r35", br.name(3)),
                () -> assertEquals("titanic", br.name(4)),
                () -> assertEquals("T18", br.name(5)),
                () -> assertEquals("sbb", br.name(6)),
                () -> assertEquals("307", br.name(7)),
                () -> assertEquals("f3", br.name(8)),
                () -> assertEquals("al2", br.name(9)),
                () -> assertEquals("1", br.name(10)),
                () -> assertEquals("m4", br.name(11)),
                () -> assertEquals("R6", br.name(12)),
                () -> assertEquals("13", br.name(13)),
                () -> assertEquals("299", br.name(14))


        );
    }

    @Test
    void sizeWorksWithBigExample() {
        assertEquals(15, br.size());
    }

    @Test
    void throwsWithBigExample() {
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.name(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.name(-100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.name(10000);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.name(20);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.name(-7);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.vehicle(15);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.vehicle(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.vehicle(17);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.vehicle(-10000);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    br.vehicle(-2);
                })
        );
    }


}