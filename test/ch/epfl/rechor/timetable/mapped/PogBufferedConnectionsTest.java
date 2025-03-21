package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Bits32_24_8;

import org.junit.jupiter.api.*;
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

public class PogBufferedConnectionsTest {
    private static final int ITERATIONS = 10;

    @RepeatedTest(ITERATIONS)
    void depArrWork() {
        List<Integer> expectedDepStopId = new ArrayList<>();
        List<Integer> expectedDepMins = new ArrayList<>();
        List<Integer> expectedArrStopId = new ArrayList<>();
        List<Integer> expectedArrMins = new ArrayList<>();

        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();
        StringBuilder s = new StringBuilder();

        Random r = new Random();

        for (int i = 0; i < 100; i++) {
            if (i == 0) {
                expectedDepMins.add(r.nextInt(800, 1200));
            }
            else {
                expectedDepMins.add(expectedDepMins.get(i - 1) - r.nextInt(5));
            }
            expectedDepStopId.add(r.nextInt(54000));
            expectedArrStopId.add(r.nextInt(54000));
            expectedArrMins.add(r.nextInt(0, 2000));

            bs.append(String.format("%04X", expectedDepStopId.get(i)))
                    .append(String.format("%04X", expectedDepMins.get(i)))
                    .append(String.format("%04X", expectedArrStopId.get(i)))
                    .append(String.format("%04X", expectedArrMins.get(i)))
                    .append("00000000");
            s.append("00000000");
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        ByteBuffer sbb = ByteBuffer.wrap(hf.parseHex(s.toString()));

        BufferedConnections bc = new BufferedConnections(bb, sbb);

        List<Integer> actualDepStopId = new ArrayList<>();
        List<Integer> actualDepMins = new ArrayList<>();
        List<Integer> actualArrStopId = new ArrayList<>();
        List<Integer> actualArrMins = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            actualDepStopId.add(bc.depStopId(i));
            actualDepMins.add(bc.depMins(i));
            actualArrStopId.add(bc.arrStopId(i));
            actualArrMins.add(bc.arrMins(i));
        }

        assertAll(
                () -> assertIterableEquals(expectedArrMins, actualArrMins),
                () -> assertIterableEquals(expectedArrStopId, actualArrStopId),
                () -> assertIterableEquals(expectedDepMins, actualDepMins),
                () -> assertIterableEquals(expectedDepStopId, actualDepStopId)
        );
    }

    @RepeatedTest(ITERATIONS)
    void tripsWork() {
        List<Integer> expectedTripIds = new ArrayList<>();
        List<Integer> expectedTripPos = new ArrayList<>();

        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();
        StringBuilder sbs = new StringBuilder();

        Random r = new Random();

        for (int i = 0; i < 100; i++) {
            int tripId = r.nextInt(3000000);
            int tripPos = r.nextInt(78);

            int packed = Bits32_24_8.pack(tripId, tripPos);
            expectedTripIds.add(tripId);
            expectedTripPos.add(tripPos);

            bs.append("0000000000000000")
                    .append(String.format("%08X", packed));
            sbs.append("00000000");
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        ByteBuffer sbb = ByteBuffer.wrap(hf.parseHex(sbs.toString()));

        BufferedConnections bc = new BufferedConnections(bb, sbb);

        List<Integer> actualTripIds = new ArrayList<>();
        List<Integer> actualTripPos = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            actualTripIds.add(bc.tripId(i));
            actualTripPos.add(bc.tripPos(i));
        }

        assertAll(
                () -> assertEquals(expectedTripIds, actualTripIds),
                () -> assertEquals(expectedTripPos, actualTripPos)
        );
    }

    @Test
    void tripIdAndPosBoundaryValues() {
        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();
        StringBuilder sbs = new StringBuilder();

        int minTripId = 0;
        int maxTripId = 0xFFFFFF;
        int minTripPos = 0;
        int maxTripPos = 0xFF;

        bs.append("0000000000000000").append(String.format("%08X", Bits32_24_8.pack(minTripId, minTripPos)));
        bs.append("0000000000000000").append(String.format("%08X", Bits32_24_8.pack(maxTripId, maxTripPos)));
        sbs.append("00000000").append("00000000");

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        ByteBuffer sbb = ByteBuffer.wrap(hf.parseHex(sbs.toString()));

        BufferedConnections bc = new BufferedConnections(bb, sbb);

        assertAll(
                () -> assertEquals(minTripId, bc.tripId(0)),
                () -> assertEquals(minTripPos, bc.tripPos(0)),
                () -> assertEquals(maxTripId, bc.tripId(1)),
                () -> assertEquals(maxTripPos, bc.tripPos(1))
        );
    }

    @RepeatedTest(ITERATIONS)
    void nextConnectionWorks() {
        List<Integer> expectedNextC = new ArrayList<>();

        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();
        StringBuilder sbs = new StringBuilder();

        Random r = new Random();

        for (int i = 0; i < 100; i++) {
            int nextC = r.nextInt(100);

            expectedNextC.add(nextC);
            bs.append("000000000000000000000000");
            sbs.append(String.format("%08X", nextC));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        ByteBuffer sbb = ByteBuffer.wrap(hf.parseHex(sbs.toString()));

        BufferedConnections bc = new BufferedConnections(bb, sbb);

        List<Integer> actualNextC = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            actualNextC.add(bc.nextConnectionId(i));
        }

        assertEquals(expectedNextC, actualNextC);
    }

    @RepeatedTest(ITERATIONS)
    @Timeout(1)
    void nextConnectionLoopsAround() {
        List<Integer> nextC = new ArrayList<>();


        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();
        StringBuilder sbs = new StringBuilder();

        Random r = new Random();

        for (int i = 0; i < 300000; i++) {
            nextC.add(i);
        }

        Collections.shuffle(nextC);

        for (int i = 0; i < 300000; i++) {
            bs.append("000000000000000000000000");
            sbs.append(String.format("%08X", nextC.get(i)));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        ByteBuffer sbb = ByteBuffer.wrap(hf.parseHex(sbs.toString()));

        BufferedConnections bc = new BufferedConnections(bb, sbb);

        int targetId = r.nextInt(300000);
        int currentId = bc.nextConnectionId(targetId);

        while (currentId != targetId) {
            currentId = bc.nextConnectionId(currentId);
        }

        assertTrue(true);
    }

    @RepeatedTest(ITERATIONS)
    void sizeWorks() {
        Random r = new Random();

        int expected = r.nextInt(1, 420);
        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();
        StringBuilder sbs = new StringBuilder();

        for (int i = 0; i < expected; i++) {
            bs.append(String.format("%04X", 0))
                    .append(String.format("%04X", 0))
                    .append(String.format("%04X", 0))
                    .append(String.format("%04X", 0))
                    .append(String.format("%08X", 0));
            sbs.append(String.format("%08X", 0));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        ByteBuffer sbb = ByteBuffer.wrap(hf.parseHex(sbs.toString()));

        BufferedConnections bc = new BufferedConnections(bb, sbb);

        assertEquals(expected, bc.size());
    }

    @Test
    void sizeOfZero() {
        HexFormat hf = HexFormat.ofDelimiter("");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(""));

        BufferedConnections bc = new BufferedConnections(bb, bb);

        assertEquals(0, bc.size());
    }

    @Test
    void throwsOnEmpty() {
        ByteBuffer bb = ByteBuffer.allocate(0);
        BufferedConnections bc = new BufferedConnections(bb, bb);

        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.depStopId(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.depMins(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.arrStopId(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.arrMins(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.tripId(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.tripPos(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.nextConnectionId(0))
        );
    }

    @Test
    void throwsOnInvalidIndices() {
        HexFormat hf = HexFormat.ofDelimiter(" ");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex("00 00 00 00 00 00 00 00 00 00 00 00"));
        ByteBuffer sbb = ByteBuffer.wrap(hf.parseHex("00 00 00 00"));
        BufferedConnections bc = new BufferedConnections(bb, sbb);

        assertAll(
                () -> assertDoesNotThrow(() -> bc.depStopId(0)),
                () -> assertDoesNotThrow(() -> bc.depMins(0)),
                () -> assertDoesNotThrow(() -> bc.arrStopId(0)),
                () -> assertDoesNotThrow(() -> bc.arrMins(0)),
                () -> assertDoesNotThrow(() -> bc.tripId(0)),
                () -> assertDoesNotThrow(() -> bc.tripPos(0)),
                () -> assertDoesNotThrow(() -> bc.nextConnectionId(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.depStopId(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.depMins(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.arrStopId(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.arrMins(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.tripId(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.tripPos(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.nextConnectionId(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.depStopId(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.depMins(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.arrStopId(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.arrMins(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.tripId(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.tripPos(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bc.nextConnectionId(-1))
        );
    }
}
