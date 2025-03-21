package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.LongConsumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

public class PogBufferedTripsTest {
    private static final int ITERATIONS = 10;

    List<String> st = List.of("Michele", "Kokona", "Audrey", "Eika", "Galatea", "Meredith", "Lawine", "Kanami", "Yvette", "Fuchsia", "Flavia", "Maddelena", "Fragrans", "Celestia", "Ming", "Yugiri");

    @RepeatedTest(ITERATIONS)
    void worksOnRandomInputs() {
        List<Integer> expectedIds = new ArrayList<>();
        List<String> expectedDest = new ArrayList<>();
        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();
        Random r = new Random();

        for (int i = 0; i < 100; i++) {
            int idId = r.nextInt(3000);
            int destId = r.nextInt(st.size());

            expectedIds.add(idId);
            expectedDest.add(st.get(destId));
            bs.append(String.format("%04X", idId))
                    .append(String.format("%04X", destId));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));

        BufferedTrips bt = new BufferedTrips(st, bb);

        List<Integer> actualIds = new ArrayList<>();
        List<String> actualDest = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            actualIds.add(bt.routeId(i));
            actualDest.add(bt.destination(i));
        }

        assertAll(
                () -> assertIterableEquals(expectedIds, actualIds),
                () -> assertIterableEquals(expectedDest, actualDest)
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
                    .append(String.format("%04X", 0));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        BufferedTrips bt = new BufferedTrips(st, bb);

        assertEquals(expected, bt.size());
    }

    @Test
    void sizeOfZero() {
        HexFormat hf = HexFormat.ofDelimiter("");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(""));

        BufferedTrips bt = new BufferedTrips(st, bb);

        assertEquals(0, bt.size());
    }

    @Test
    void throwsOnEmpty() {
        ByteBuffer bb = ByteBuffer.allocate(0);
        BufferedTrips bt = new BufferedTrips(null, bb);

        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.routeId(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.destination(0))
        );
    }

    @Test
    void throwsOnInvalidIndices() {
        HexFormat hf = HexFormat.ofDelimiter(" ");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex("00 00 00 00"));
        BufferedTrips bt = new BufferedTrips(st, bb);

        assertAll(
                () -> assertDoesNotThrow(() -> bt.routeId(0)),
                () -> assertDoesNotThrow(() -> bt.destination(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.routeId(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.destination(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.routeId(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.destination(1))
        );
    }
}
