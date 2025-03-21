package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;

import java.util.*;
import java.util.function.LongConsumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

public class PogBufferedRoutesTest {

    private static final int ITERATIONS = 10;

    List<String> st = List.of("Michele", "Kokona", "Audrey", "Eika", "Galatea", "Meredith", "Lawine", "Kanami", "Yvette", "Fuchsia", "Flavia", "Maddelena", "Fragrans", "Celestia", "Ming", "Yugiri");
    List<Vehicle> v = Vehicle.ALL;

    @RepeatedTest(ITERATIONS)
    void worksOnRandomInputs() {
        List<String> expectedNames = new ArrayList<>();
        List<Vehicle> expectedVehicles = new ArrayList<>();
        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();
        Random r = new Random();

        for (int i = 0; i < 100; i++) {
            int nameId = r.nextInt(st.size());
            int vehicleId = r.nextInt(v.size());

            expectedNames.add(st.get(nameId));
            expectedVehicles.add(v.get(vehicleId));
            bs.append(String.format("%04X", nameId))
                    .append(String.format("%02X", vehicleId));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));

        BufferedRoutes br = new BufferedRoutes(st, bb);

        List<String> actualNames = new ArrayList<>();
        List<Vehicle> actualVehicles = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            actualNames.add(br.name(i));
            actualVehicles.add(br.vehicle(i));
        }

        assertAll(
                () -> assertIterableEquals(expectedNames, actualNames),
                () -> assertIterableEquals(expectedVehicles, actualVehicles)
        );
    }

    @RepeatedTest(ITERATIONS)
    void sizeWorks() {
        Random r = new Random();

        int expected = r.nextInt(1, 420);
        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();

        for (int i = 0; i < expected; i++) {
            bs.append(String.format("%04X", 0))
                    .append(String.format("%02X", 0));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        BufferedRoutes br = new BufferedRoutes(st, bb);

        assertEquals(expected, br.size());
    }

    @Test
    void sizeOfZero() {
        HexFormat hf = HexFormat.ofDelimiter("");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(""));

        BufferedRoutes br = new BufferedRoutes(st, bb);

        assertEquals(0, br.size());
    }

    @Test
    void throwsOnEmpty() {
        ByteBuffer bb = ByteBuffer.allocate(0);
        BufferedRoutes br = new BufferedRoutes(null, bb);

        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> br.name(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> br.vehicle(0))
        );
    }

    @Test
    void throwsOnInvalidIndices() {
        HexFormat hf = HexFormat.ofDelimiter(" ");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex("00 00 00"));
        BufferedRoutes br = new BufferedRoutes(st, bb);

        assertAll(
                () -> assertDoesNotThrow(() -> br.name(0)),
                () -> assertDoesNotThrow(() -> br.vehicle(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> br.name(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> br.vehicle(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> br.name(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> br.vehicle(1))
        );
    }
}
