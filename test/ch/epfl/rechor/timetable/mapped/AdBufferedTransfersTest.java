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
                () -> assertEquals(0 , a.depStationId(0)),
                () -> assertEquals(1 , a.depStationId(1)),
                () -> assertEquals(1 , a.depStationId(2)),
                () -> assertEquals(3 , a.depStationId(3)),
                () -> assertEquals(5 , a.depStationId(4)));
    }

    @Test
    void minWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(3 , a.minutes(0)),
                () -> assertEquals(5 , a.minutes(1)),
                () -> assertEquals(2 , a.minutes(2)),
                () -> assertEquals(4 , a.minutes(3)),
                () -> assertEquals(8 , a.minutes(4)));
    }

    @Test
    void arrivingAtWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(2, PackedRange.length(a.arrivingAt(2))),
                () -> assertEquals(0, PackedRange.startInclusive(a.arrivingAt(2)) ),
                () -> assertEquals(2, PackedRange.endExclusive(a.arrivingAt(2))),
                () -> assertEquals(2, PackedRange.length(a.arrivingAt(3))),
                () -> assertEquals(2, PackedRange.startInclusive(a.arrivingAt(3)) ),
                () -> assertEquals(4, PackedRange.endExclusive(a.arrivingAt(3))),
                () -> assertEquals(0, a.arrivingAt(1))
        );

    }

    @Test
    void minutesBetweenWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(3, a.minutesBetween(0, 2)),
                () -> assertEquals(5, a.minutesBetween(1,2)),
                () -> assertEquals(2, a.minutesBetween(1,3)),
                () -> assertEquals(4, a.minutesBetween(3,3)),
                () -> assertEquals(8, a.minutesBetween(5,7))
        );
    }

    @Test
    void sizeWorksWithTrivialExample() {
        assertEquals(5, a.size());
    }

    @Test
    void minutesBetweenThrows(){
        assertAll(
                () -> assertThrows(NoSuchElementException.class, () -> {
                   a.minutesBetween(0,1);
                }),
                () -> assertThrows(NoSuchElementException.class, () -> {
                    a.minutesBetween(5, 6);
                }),
                () -> assertThrows(NoSuchElementException.class, () -> {
                    a.minutesBetween(5,5);
                }),
                () -> assertThrows(NoSuchElementException.class, () -> {
                    a.minutesBetween(-1,- 8);
                }),
                () -> assertThrows(NoSuchElementException.class, () -> {
                    a.minutesBetween(-1000, 300);
                })


        );
    }
}