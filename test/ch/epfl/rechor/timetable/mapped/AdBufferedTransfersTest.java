package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.PackedRange;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class AdBufferedTransfersTest {

    /*Example Simple
     0|  2 | 3min
     1 | 2 | 5min
     1 | 3 | 2 min
     3| 3 | 4min
     5 | 7 | 8min
     */

    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    BufferedTransfers a = new BufferedTransfers(ByteBuffer.wrap(hexFormat.parseHex("00 00 00 02 03 00 01 00 02 05" +
            " 00 01 00 03 02 00 03 00 03 04 00 05 00 07 08")));


    @Test
    void depStationIdWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(0, a.depStationId(0)),
                () -> assertEquals(1, a.depStationId(1)),
                () -> assertEquals(1, a.depStationId(2)),
                () -> assertEquals(3, a.depStationId(3)),
                () -> assertEquals(5, a.depStationId(4)));
    }

    @Test
    void minWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(3, a.minutes(0)),
                () -> assertEquals(5, a.minutes(1)),
                () -> assertEquals(2, a.minutes(2)),
                () -> assertEquals(4, a.minutes(3)),
                () -> assertEquals(8, a.minutes(4)));
    }

    @Test
    void arrivingAtWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(2, PackedRange.length(a.arrivingAt(2))),
                () -> assertEquals(0, PackedRange.startInclusive(a.arrivingAt(2))),
                () -> assertEquals(2, PackedRange.endExclusive(a.arrivingAt(2))),
                () -> assertEquals(2, PackedRange.length(a.arrivingAt(3))),
                () -> assertEquals(2, PackedRange.startInclusive(a.arrivingAt(3))),
                () -> assertEquals(4, PackedRange.endExclusive(a.arrivingAt(3))),
                () -> assertEquals(0, a.arrivingAt(1))
        );

    }

    @Test
    void minutesBetweenWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(3, a.minutesBetween(0, 2)),
                () -> assertEquals(5, a.minutesBetween(1, 2)),
                () -> assertEquals(2, a.minutesBetween(1, 3)),
                () -> assertEquals(4, a.minutesBetween(3, 3)),
                () -> assertEquals(8, a.minutesBetween(5, 7))
        );
    }

    @Test
    void sizeWorksWithTrivialExample() {
        assertEquals(5, a.size());
    }

    @Test
    void minutesBetweenThrows() {
        assertAll(
                () -> assertThrows(NoSuchElementException.class, () -> {
                    a.minutesBetween(0, 1);
                }),
                () -> assertThrows(NoSuchElementException.class, () -> {
                    a.minutesBetween(5, 6);
                }),
                () -> assertThrows(NoSuchElementException.class, () -> {
                    a.minutesBetween(5, 5);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.minutesBetween(-1, -8);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.minutesBetween(-1000, 300);
                })


        );
    }




    /*Big Example

    12 | 0 | 7 min
    15 | 0 | 17 min
    4 | 0 | 4 min
    5 | 1 | 2 min
     0|  2 | 3min
     1 | 2 | 5min
     1 | 3 | 2 min
     3| 3 | 4min
     5 | 7 | 8min
     10 | 7 | 97 min
     18 | 7 | 13 min
     12 | 7 | 14 min
     3 | 7 | 1 min
     26 | 17 | 20 min
     27 | 27 | 2 min
     */

    BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(hexFormat.parseHex("00 0c 00 00 07 00 0f 00 00 11 00 04 00 00 04" +
            " 00 05 00 01 02 00 00 00 02 03 00 01 00 02 05 00 01 00 03 02 00 03 00 03 04 00 05 00 07 08" +
            " 00 0a 00 07 61 00 12 00 07 0d 00 0c 00 07 0e 00 03 00 07 01 00 1a 00 11 14 00 1b 00 1b 02")));

    @Test
    void depStationIdWorksWithBigExample() {
        assertAll(
                () -> assertEquals(12, b.depStationId(0)),
                () -> assertEquals(15, b.depStationId(1)),
                () -> assertEquals(4, b.depStationId(2)),
                () -> assertEquals(5, b.depStationId(3)),
                () -> assertEquals(0, b.depStationId(4)),
                () -> assertEquals(1, b.depStationId(5)),
                () -> assertEquals(1, b.depStationId(6)),
                () -> assertEquals(3, b.depStationId(7)),
                () -> assertEquals(5, b.depStationId(8)),
                () -> assertEquals(10, b.depStationId(9)),
                () -> assertEquals(18, b.depStationId(10)),
                () -> assertEquals(12, b.depStationId(11)),
                () -> assertEquals(3, b.depStationId(12)),
                () -> assertEquals(26, b.depStationId(13)),
                () -> assertEquals(27, b.depStationId(14))
        );
    }

    @Test
    void minWorksWithBigExample() {
        assertAll(
                () -> assertEquals(7, b.minutes(0)),
                () -> assertEquals(17, b.minutes(1)),
                () -> assertEquals(4, b.minutes(2)),
                () -> assertEquals(2, b.minutes(3)),
                () -> assertEquals(3, b.minutes(4)),
                () -> assertEquals(5, b.minutes(5)),
                () -> assertEquals(2, b.minutes(6)),
                () -> assertEquals(4, b.minutes(7)),
                () -> assertEquals(8, b.minutes(8)),
                () -> assertEquals(97, b.minutes(9)),
                () -> assertEquals(13, b.minutes(10)),
                () -> assertEquals(14, b.minutes(11)),
                () -> assertEquals(1, b.minutes(12)),
                () -> assertEquals(20, b.minutes(13)),
                () -> assertEquals(2, b.minutes(14))
        );
    }

    @Test
    void arrivingAtWorksWithBigExample() {
        assertAll(
                () -> assertEquals(3, PackedRange.length(b.arrivingAt(0))),
                () -> assertEquals(0, PackedRange.startInclusive(b.arrivingAt(0))),
                () -> assertEquals(3, PackedRange.endExclusive(b.arrivingAt(0))),

                () -> assertEquals(1, PackedRange.length(b.arrivingAt(1))),
                () -> assertEquals(3, PackedRange.startInclusive(b.arrivingAt(1))),
                () -> assertEquals(4, PackedRange.endExclusive(b.arrivingAt(1))),

                () -> assertEquals(2, PackedRange.length(b.arrivingAt(2))),
                () -> assertEquals(4, PackedRange.startInclusive(b.arrivingAt(2))),
                () -> assertEquals(6, PackedRange.endExclusive(b.arrivingAt(2))),

                () -> assertEquals(2, PackedRange.length(b.arrivingAt(3))),
                () -> assertEquals(6, PackedRange.startInclusive(b.arrivingAt(3))),
                () -> assertEquals(8, PackedRange.endExclusive(b.arrivingAt(3))),

                () -> assertEquals(769, b.arrivingAt(1)),

                () -> assertEquals(0 , b.arrivingAt(5)),

                () -> assertEquals(5, PackedRange.length(b.arrivingAt(7))),
                () -> assertEquals(8, PackedRange.startInclusive(b.arrivingAt(7))),
                () -> assertEquals(13, PackedRange.endExclusive(b.arrivingAt(7))),

                () -> assertEquals(1, PackedRange.length(b.arrivingAt(27))),
                () -> assertEquals(14, PackedRange.startInclusive(b.arrivingAt(27))),
                () -> assertEquals(15, PackedRange.endExclusive(b.arrivingAt(27)))
        );

    }

    @Test
    void minutesBetweenWorksWithBigExample() {
        assertAll(
                () -> assertEquals(7, b.minutesBetween(12, 0)),
                () -> assertEquals(17, b.minutesBetween(15, 0)),
                () -> assertEquals(4, b.minutesBetween(4, 0)),
                () -> assertEquals(2, b.minutesBetween(5, 1)),
                () -> assertEquals(3, b.minutesBetween(0, 2)),
                () -> assertEquals(5, b.minutesBetween(1, 2)),
                () -> assertEquals(2, b.minutesBetween(1, 3)),
                () -> assertEquals(4, b.minutesBetween(3, 3)),
                () -> assertEquals(8, b.minutesBetween(5, 7)),
                () -> assertEquals(97, b.minutesBetween(10, 7)),
                () -> assertEquals(13, b.minutesBetween(18, 7)),
                () -> assertEquals(14, b.minutesBetween(12, 7)),
                () -> assertEquals(1, b.minutesBetween(3, 7)),
                () -> assertEquals(20, b.minutesBetween(26, 17)),
                () -> assertEquals(2, b.minutesBetween(27, 27))
                );
    }

    @Test
    void sizeWorksWithBigExample() {
        assertEquals(15, b.size());
    }

    @Test
    void minutesBetweenThrowsWithBigExample() {
        assertAll(
                () -> assertThrows(NoSuchElementException.class, () -> {
                    b.minutesBetween(0, 1);
                }),
                () -> assertThrows(NoSuchElementException.class, () -> {
                    b.minutesBetween(5, 6);
                }),
                () -> assertThrows(NoSuchElementException.class, () -> {
                    b.minutesBetween(5, 5);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.minutesBetween(-1, -8);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.minutesBetween(-1000, 300);
                })


        );
    }

    @Test
    void arrivingAtThrowsWithBigExample(){
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.arrivingAt(28);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.arrivingAt(-5);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.arrivingAt(100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.arrivingAt(-10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.arrivingAt(-1);
                })
        );
    }

    @Test
    void throwsWithBigExample(){
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.minutes(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.minutes(15);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.minutes(25);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.depStationId(17);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.depStationId(-10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    a.depStationId(100);
                })

        );
    }


}