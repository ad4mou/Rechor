package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdBufferedConnectionsTest {
    //Objectif tout tester avec un exemple simple et un compliqué
    //exemple simple :

    /*
    0 |  Stop 0 | 8h | Stop 1 | 9h | Course 5 position 3 -> Next is 2
    1 |  Stop 4 | 7h38| Stop 7| 9h20 | Course 12 position 8 -> Next is 0
    2 | Stop 3 | 10h01 | Stop 10 | 10h10 | Course 10 position 62 -> Next is 1
     */

    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    BufferedConnections a = new BufferedConnections(
            ByteBuffer.wrap(hexFormat.parseHex("00 00 01 e0 00 01 02 1c 00 00 05 03 00 04 01 ca 00 07 02 30 00 00 0c 08 00 03 " +
                    "02 59 00 0a 02 62 00 00 0a 3e")),
            ByteBuffer.wrap(hexFormat.parseHex("00 00 00 02 00 00 00 00 00 00 00 01")));


    @Test
    void depStopIdWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(0, a.depStopId(0)),
                () -> assertEquals(4, a.depStopId(1)),
                () -> assertEquals(3, a.depStopId(2))
        );
    }


    @Test
    void arrStopIdWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(1, a.arrStopId(0)),
                () -> assertEquals(7, a.arrStopId(1)),
                () -> assertEquals(10, a.arrStopId(2))
        );

    }

    @Test
    void arrMinsWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(540, a.arrMins(0)),
                () -> assertEquals(560, a.arrMins(1)),
                () -> assertEquals(610, a.arrMins(2))
        );
    }

    @Test
    void tripIdWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(5, a.tripId(0)),
                () -> assertEquals(12, a.tripId(1)),
                () -> assertEquals(10, a.tripId(2))
        );
    }

    @Test
    void tripPosWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(3, a.tripPos(0)),
                () -> assertEquals(8, a.tripPos(1)),
                () -> assertEquals(62, a.tripPos(2))
        );
    }

    @Test
    void nextConnectionIdWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(2, a.nextConnectionId(0)),
                () -> assertEquals(0, a.nextConnectionId(1)),
                () -> assertEquals(1, a.nextConnectionId(2))
        );
    }

    @Test
    void size() {
        assertEquals(3, a.size());
    }


    /* Big Example
    0 | Stop 16 | 10h[J+1] | Stop 4 | 11h33[J+1] | Course 3 position 0 -> Next is 530
    1 | Stop 2 | 23h01 | Stop 3 | 00h00 | Course 76 position 14 -> Next is 238
    2 | Stop 0 | 8h | Stop 1 | 9h | Course 5 position 3 -> Next is 103
    3 | Stop 3 | 10h01 | Stop 10 | 10h10 | Course 10 position 62 -> Next is 1200
    4 | Stop 23 | 9h12 | Stop 18 |9h58 | Course 12 position 7 -> Next is 5
    5 | Stop 4 | 7h38| Stop 7| 9h20 | Course 12 position 8 -> Next is 11
    6 | Stop 2 | 6h04 | Stop 10 | 8h05| Course 76 position 13 -> Next is 1
    7 | Stop 120 | 3h01 | Stop 1 | 12h08 | Course 53 position 2 -> Next is 10
     */

    BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(hexFormat.parseHex("00 10 07 f8 00 04 08 55 00 00 03 00" +
            " 00 02 05 65 00 03 05 a0 00 00 4c 0e" +
            " 00 00 01 e0 00 01 02 1c 00 00 05 03" +
            " 00 03 02 59 00 0a 02 62 00 00 0a 3e" +
            " 00 17 02 28 00 12 02 56 00 00 0c 07" +
            " 00 04 01 ca 00 07 02 30 00 00 0c 08" +
            " 00 02 01 6c 00 0a 01 e5 00 00 4c 0d" +
            " 00 78 00 b5 00 01 02 d8 00 00 35 02")),
            ByteBuffer.wrap(hexFormat.parseHex("00 00 02 12 00 00 00 ee 00 00 00 67 " +
                    "00 00 04 b0 00 00 00 05 00 00 00 0b 00 00 00 01 00 00 00 0a")));


    @Test
    void depStopIdWorksWithBigExample() {
        assertAll(
                () -> assertEquals(0, b.depStopId(2)),
                () -> assertEquals(4, b.depStopId(5)),
                () -> assertEquals(3, b.depStopId(3)),
                () -> assertEquals(16, b.depStopId(0)),
                () -> assertEquals(2, b.depStopId(1)),
                () -> assertEquals(23, b.depStopId(4)),
                () -> assertEquals(2, b.depStopId(6)),
                () -> assertEquals(120, b.depStopId(7))
        );
    }

    @Test
    void depMinsWorksWithBigExample() {
        assertAll(
                () -> assertEquals(2040, b.depMins(0)),
                () -> assertEquals(1381, b.depMins(1)),
                () -> assertEquals(480, b.depMins(2)),
                () -> assertEquals(601, b.depMins(3)),
                () -> assertEquals(552, b.depMins(4)),
                () -> assertEquals(458, b.depMins(5)),
                () -> assertEquals(364, b.depMins(6)),
                () -> assertEquals(181, b.depMins(7))
        );
    }

    @Test
    void arrStopIdWorksWithBigExample() {
        assertAll(
                () -> assertEquals(4, b.arrStopId(0)),
                () -> assertEquals(3, b.arrStopId(1)),
                () -> assertEquals(1, b.arrStopId(2)),
                () -> assertEquals(10, b.arrStopId(3)),
                () -> assertEquals(18, b.arrStopId(4)),
                () -> assertEquals(7, b.arrStopId(5)),
                () -> assertEquals(10, b.arrStopId(6)),
                () -> assertEquals(1, b.arrStopId(7))
        );

    }

    @Test
    void arrMinsWorksWithBigExample() {
        assertAll(
                () -> assertEquals(2133, b.arrMins(0)),
                () -> assertEquals(1440, b.arrMins(1)),
                () -> assertEquals(540, b.arrMins(2)),
                () -> assertEquals(610, b.arrMins(3)),
                () -> assertEquals(598, b.arrMins(4)),
                () -> assertEquals(560, b.arrMins(5)),
                () -> assertEquals(485, b.arrMins(6)),
                () -> assertEquals(728, b.arrMins(7))

        );
    }

    @Test
    void tripIdWorksWithBigExample() {
        assertAll(
                () -> assertEquals(3, b.tripId(0)),
                () -> assertEquals(76, b.tripId(1)),
                () -> assertEquals(5, b.tripId(2)),
                () -> assertEquals(10, b.tripId(3)),
                () -> assertEquals(12, b.tripId(4)),
                () -> assertEquals(12, b.tripId(5)),
                () -> assertEquals(76, b.tripId(6)),
                () -> assertEquals(53, b.tripId(7))

        );
    }

    @Test
    void tripPosWorksWithBigExample() {
        assertAll(
                () -> assertEquals(0, b.tripPos(0)),
                () -> assertEquals(14, b.tripPos(1)),
                () -> assertEquals(3, b.tripPos(2)),
                () -> assertEquals(62, b.tripPos(3)),
                () -> assertEquals(7, b.tripPos(4)),
                () -> assertEquals(8, b.tripPos(5)),
                () -> assertEquals(13, b.tripPos(6)),
                () -> assertEquals(2, b.tripPos(7))
        );
    }

    @Test
    void nextConnectionIdWorksWithBigExample() {
        assertAll(
                () -> assertEquals(530, b.nextConnectionId(0)),
                () -> assertEquals(238, b.nextConnectionId(1)),
                () -> assertEquals(103, b.nextConnectionId(2)),
                () -> assertEquals(1200, b.nextConnectionId(3)),
                () -> assertEquals(5, b.nextConnectionId(4)),
                () -> assertEquals(11, b.nextConnectionId(5)),
                () -> assertEquals(1, b.nextConnectionId(6)),
                () -> assertEquals(10, b.nextConnectionId(7))
        );
    }

    @Test
    void sizeWorksWithBigExample() {
        assertEquals(8, b.size());
    }

    @Test
    void throwsWithBigExample() {
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.depStopId(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.depStopId(9);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.depMins(-12);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.depMins(10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.arrStopId(11);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.arrStopId(-11);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.arrMins(8);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.arrMins(-4);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    b.tripId(-8);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () ->  {
                    b.tripId(12);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () ->  {
                    b.tripPos(100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () ->  {
                    b.tripId(-48);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () ->  {
                    b.nextConnectionId(100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () ->  {
                    b.nextConnectionId(-1000);
                })
                );
    }
}