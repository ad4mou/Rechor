package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class SaBufferedConnectionsTest {
    @Test
    public void connectionUnitaire() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ")
                .append("00 96 ")
                .append("00 02 ")
                .append("00 C9 ")
                .append("00 00 47 1F");

        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes = hexFormat.parseHex(s);
        byte[] bytes2 = hexFormat.parseHex(s2);

        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(150, b.depMins(0));
        assertEquals(201, b.arrMins(0));
        assertEquals(1, b.depStopId(0));
        assertEquals(2, b.arrStopId(0));
        assertEquals(71, b.tripId(0));
        assertEquals(31, b.tripPos(0));

        assertEquals(4, b.nextConnectionId(0));

    }

    @Test
    public void verifIndexOutOfBoundsException(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        StringBuilder s2 = new StringBuilder();

        byte[] bytes = hexFormat.parseHex(s);
        byte[] bytes2 = hexFormat.parseHex(s2);

        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(0, b.size());
        assertThrows(IndexOutOfBoundsException.class, ()-> b.depStopId(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.depMins(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.arrStopId(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.arrMins(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.tripId(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.tripPos(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.nextConnectionId(1));

    }



    @Test
    public void sizeTest1() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(3, b.size());

    }

    @Test
    public void sizeTest2() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("");
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));
        assertEquals(0, b.size());

    }

    @Test
    public void sizeTest3() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 00 00 00 00 00 00 00 00 00");
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));
        assertEquals(1, b.size());

    }

    @Test
    public void sizeTest4() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00");
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        assertThrows(IllegalArgumentException.class, ()->{
            BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));
            assertEquals(1, b.size());
        });
    }

    @Test
    public void sizeTest5() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07 ");

        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("00 AF 00 07");



        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(38, b.size());

    }



    @Test
    public void depStopIdTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStopId(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStopId(3);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStopId(9);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStopId(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStopId(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStopId(2685875);
        });

    }

    @Test
    public void depStopIdTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 00 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(0, b.depStopId(0));
        assertEquals(4*16 + 11, b.depStopId(1));
        assertEquals(9*16 + 6, b.depStopId(2));

    }


    @Test
    public void depMinsTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(16*16*16 * 10 + 16*16*11, b.depMins(0));
        assertEquals(3, b.depMins(1));
        assertEquals(16*16*16*12+16*16*12+6, b.depMins(2));

    }

    @Test
    public void depMinsTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depMins(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depMins(3);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depMins(9);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depMins(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depMins(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStopId(2685875);
        });

    }




    @Test
    public void arrStopIdTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("C0 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(16 + 9, b.arrStopId(0));
        assertEquals(6*16+4, b.arrStopId(1));
        assertEquals(16*16*16*12+16*10 + 15, b.arrStopId(2));

    }

    @Test
    public void arrStopIdTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStopId(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStopId(3);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStopId(9);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStopId(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStopId(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStopId(2685875);
        });

    }



    @Test
    public void arrMinsTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("C0 AF FD 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(1, b.arrMins(0));
        assertEquals(4, b.arrMins(1));
        assertEquals(16*16*16*15 + 16*16*13 +7, b.arrMins(2));

    }

    @Test
    public void arrMinsTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrMins(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrMins(3);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrMins(9);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrMins(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrMins(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrMins(2685875);
        });

    }


    @Test
    public void tripIdTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("C0 AF FD 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals((3*16*16*16*16*16+2*16*16*16*16 + 2)>>>8, b.tripId(0));
        assertEquals((7*16*16*16*16*16+13*16*16*16*16+5)>>>8, b.tripId(1));
        assertEquals((15*16*16*16*16*16*16*16+15*16*16*16*16*16*16+15*16*16*16*16*16+15*16*16*16*16+7)>>>8, b.tripId(2));

    }

    @Test
    public void tripIdTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripId(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripId(3);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripId(9);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripId(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripId(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripId(2685875);
        });

    }


    @Test
    public void tripPosTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("C0 AF FD 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals((3*16*16*16*16*16+2*16*16*16*16 + 2) & 0xFF, b.tripPos(0));
        assertEquals((7*16*16*16*16*16+13*16*16*16*16+5)  & 0xFF, b.tripPos(1));
        assertEquals((15*16*16*16*16*16*16*16+15*16*16*16*16*16*16+15*16*16*16*16*16+15*16*16*16*16+7)  & 0xFF, b.tripPos(2));

    }

    @Test
    public void tripPosTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripPos(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripPos(3);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripPos(9);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripPos(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripPos(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.tripPos(2685875);
        });

    }





    @Test
    public void nextConnectionIdTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("C0 AF FD 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("CC F0 01 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertEquals(16*16*16*16*16*16*16*12+16*16*16*16*16*16*12+16*16*16*16*16*15+1*16*16+4, b.nextConnectionId(0));

    }

    @Test
    public void nextConnectionIdTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 AB 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");

        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");

        s.append("00 96 CC 06 ");
        s.append("00 AF 00 07 ");
        s.append("FF FF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        StringBuilder s2 = new StringBuilder();
        s2.append("00 00 00 04");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedConnections b = new BufferedConnections(ByteBuffer.wrap(bytes), ByteBuffer.wrap(bytes2));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.nextConnectionId(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.nextConnectionId(3);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.nextConnectionId(9);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.nextConnectionId(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.nextConnectionId(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.nextConnectionId(2685875);
        });

    }
    

}
