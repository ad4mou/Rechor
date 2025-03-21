package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.journey.Vehicle;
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

public class PogBufferedTransfersTest {
    private static final int ITERATIONS = 10;

    @RepeatedTest(ITERATIONS)
    void depStationMinWork() {
        List<Integer> expectedDepStationId = new ArrayList<>();
        List<Integer> expectedMins = new ArrayList<>();

        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();

        Random r = new Random();
        for (int i = 0; i < 100; i++) {
            int depId = r.nextInt(3000);
            int mins = r.nextInt(99);

            expectedDepStationId.add(depId);
            expectedMins.add(mins);
            bs.append(String.format("%04X", depId))
                    .append(String.format("%04X", i / 3))
                    .append(String.format("%02X", mins));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));

        BufferedTransfers bt = new BufferedTransfers(bb);

        List<Integer> actualDepStationId = new ArrayList<>();
        List<Integer> actualMins = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            actualDepStationId.add(bt.depStationId(i));
            actualMins.add(bt.minutes(i));
        }

        assertAll(
                () -> assertIterableEquals(expectedDepStationId, actualDepStationId),
                () -> assertIterableEquals(expectedMins, actualMins)
        );
    }

    @RepeatedTest(ITERATIONS)
    void arrivingAtWorks() {
        List<Integer> arrStationIds = new ArrayList<>();
        List<Integer> expectedPacked = new ArrayList<>();
        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();

        Random r = new Random();

        int j = 0;
        int arrStationId = 0;

        for (int i = 0; i < 100; i++) {
            arrStationId += r.nextInt(5, 10);
            int changeCount = r.nextInt(1,20);

            int packed = PackedRange.pack(j, j + changeCount);


            arrStationIds.add(arrStationId);
            expectedPacked.add(packed);

            for (int k = 0; k < changeCount; k++) {
                bs.append(String.format("%04X", r.nextInt(3000)))
                        .append(String.format("%04X", arrStationId))
                        .append(String.format("%02X", r.nextInt(99)));
            }

            j += changeCount;
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));

        BufferedTransfers bt = new BufferedTransfers(bb);

        List<Integer> actualPacked = new ArrayList<>();

        for (int id : arrStationIds) {
            actualPacked.add(bt.arrivingAt(id));
        }

        assertIterableEquals(expectedPacked, actualPacked);
    }

    @RepeatedTest(ITERATIONS)
    void minutesBetweenWorks() {
        List<Integer> arrStationIds = new ArrayList<>();
        List<Integer> depStationIds = new ArrayList<>();
        List<Integer> expectedMinutes = new ArrayList<>();
        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();

        Random r = new Random();

        int arrStationId = 0;
        for (int i = 0; i < 1000; i++) {
            arrStationId += r.nextInt(1,20);
            int depStationId = r.nextInt(3000);
            int minutes = r.nextInt(99);

            arrStationIds.add(arrStationId);
            depStationIds.add(depStationId);
            expectedMinutes.add(minutes);

            bs.append(String.format("%04X", depStationId))
                    .append(String.format("%04X", arrStationId))
                    .append(String.format("%02X", minutes));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));

        BufferedTransfers bt = new BufferedTransfers(bb);

        List<Integer> actualMinutes = new ArrayList<Integer>();

        for (int i = 0; i < 1000; i++) {
            actualMinutes.add(bt.minutesBetween(depStationIds.get(i), arrStationIds.get(i)));
        }

        assertIterableEquals(expectedMinutes, actualMinutes);
    }

    @RepeatedTest(ITERATIONS)
    void sizeWorks() {
        Random r = new Random();

        int expected = r.nextInt(1, 420);
        HexFormat hf = HexFormat.ofDelimiter("");
        StringBuilder bs = new StringBuilder();

        for (int i = 0; i < expected; i++) {
            bs.append(String.format("%04X", 0))
                    .append(String.format("%04X", i))
                    .append(String.format("%02X", 0));
        }

        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(bs.toString()));
        BufferedTransfers bt = new BufferedTransfers(bb);

        assertEquals(expected, bt.size());
    }

    @Test
    void sizeOfZero() {
        HexFormat hf = HexFormat.ofDelimiter("");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex(""));

        BufferedTransfers bt = new BufferedTransfers(bb);

        ByteBuffer bb2 = ByteBuffer.allocate(0);
        BufferedTransfers bt2 = new BufferedTransfers(bb2);

        assertAll(
                () -> assertEquals(0, bt.size()),
                () -> assertEquals(0, bt2.size())
        );
    }

    @Test
    void throwsOnEmpty() {
        ByteBuffer bb = ByteBuffer.allocate(0);
        BufferedTransfers bt = new BufferedTransfers(bb);

        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.depStationId(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.minutes(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.arrivingAt(0)), // fails
                () -> assertThrows(RuntimeException.class, () -> bt.minutesBetween(0, 0))
        );
    }

    @Test
    void throwsOnInvalidIndices() {
        HexFormat hf = HexFormat.ofDelimiter(" ");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex("00 00 00 00 00"));
        BufferedTransfers bt = new BufferedTransfers(bb);

        assertAll(
                () -> assertDoesNotThrow(() -> bt.depStationId(0)),
                () -> assertDoesNotThrow(() -> bt.minutes(0)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.depStationId(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.minutes(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.depStationId(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.minutes(1))
        );
    }

    @Test
    void throwsCorrectExceptions() {
        HexFormat hf = HexFormat.ofDelimiter(" ");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex("00 01 00 02 05"));
        BufferedTransfers bt = new BufferedTransfers(bb);

        assertAll(
                () -> assertDoesNotThrow(() -> bt.depStationId(0)),
                () -> assertDoesNotThrow(() -> bt.minutes(0)),
                () -> assertDoesNotThrow(() -> bt.arrivingAt(2)),
                () -> assertDoesNotThrow(() -> bt.minutesBetween(1, 2)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.arrivingAt(-1)),
                () -> assertEquals(PackedRange.pack(0, 0), bt.arrivingAt(0)),
                () -> assertEquals(PackedRange.pack(0, 0), bt.arrivingAt(1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> bt.arrivingAt(3)),
                () -> assertThrows(NoSuchElementException.class, () -> bt.minutesBetween(0, 2)),
                () -> assertThrows(NoSuchElementException.class, () -> bt.minutesBetween(0, 0)),
                () -> assertThrows(RuntimeException.class, () -> bt.minutesBetween(-1, -1)),
                () -> assertThrows(RuntimeException.class, () -> bt.minutesBetween(3, 3)),
                () -> assertThrows(RuntimeException.class, () -> bt.minutesBetween(3, 2))
        );
    }
    @Test
    void EasyTestToUnderstand() {
        HexFormat hf = HexFormat.ofDelimiter(" ");
        ByteBuffer bb = ByteBuffer.wrap(hf.parseHex("00 01 00 02 09" +
                " 00 12 00 02 12" +
                " 00 04 00 08 22"));

        BufferedTransfers bt = new BufferedTransfers(bb);

        System.out.println(bt.minutesBetween(1,2));
        System.out.println(bt.minutesBetween(18,2));
        System.out.println(bt.minutesBetween(4,8));
        System.out.println("packed : " + bt.arrivingAt(2));
        System.out.println(bt.arrivingAt(8));
    }
}
