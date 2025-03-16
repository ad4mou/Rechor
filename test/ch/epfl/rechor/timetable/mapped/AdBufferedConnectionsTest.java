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
    void depMinsWorksWithTrivialExample() {
        assertAll(
                () -> assertEquals(1, a.arrStopId(0)),
                () -> assertEquals(7, a.arrStopId(1)),
                () -> assertEquals(10, a.arrStopId(2))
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
}