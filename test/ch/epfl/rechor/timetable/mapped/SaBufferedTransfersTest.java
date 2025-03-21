package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.PackedRange;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.NoSuchElementException;

import static ch.epfl.rechor.Bits32_24_8.pack;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SaBufferedTransfersTest {
    @Test
    public void transfers() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 00 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("00 05 ").append("00 02 ").append("05");

        byte[] bytes = hexFormat.parseHex(s);

        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));
        for(int i = 0 ; i < b.size() ; i++) {
            assertEquals(i+1, b.depStationId(i));
        }

        assertEquals(9, b.minutes(0));
        assertEquals(8, b.minutes(1));
        assertEquals(7, b.minutes(2));
        assertEquals(6, b.minutes(3));
        assertEquals(5, b.minutes(4));

        assertEquals(PackedRange.pack(0,1), b.arrivingAt(0));
        assertEquals(PackedRange.pack(1,4), b.arrivingAt(1));
        assertEquals(PackedRange.pack(4,5), b.arrivingAt(2));

        assertEquals(5, b.minutesBetween(5,2));
        assertThrows(NoSuchElementException.class, ()->b.minutesBetween(1,1));

    }

    @Test
    public void testArrAt1() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("00 07 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05");

        byte[] bytes = hexFormat.parseHex(s);

        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertEquals(PackedRange.pack(0,1), b.arrivingAt(4));
        assertEquals(PackedRange.pack(1,4), b.arrivingAt(1));
        assertEquals(PackedRange.pack(4,10), b.arrivingAt(8));
        assertEquals(PackedRange.pack(10,12), b.arrivingAt(10));
    }

    @Test
    public void testArrAt2() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("00 07 ").append("00 09 ").append("05 ");
        s.append("00 08 ").append("00 02 ").append("04 ");
        s.append("00 08 ").append("00 08 ").append("03 ");
        s.append("00 08 ").append("00 07 ").append("02 ");
        s.append("00 08 ").append("00 07 ").append("01");

        byte[] bytes = hexFormat.parseHex(s);

        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertEquals(PackedRange.pack(0,1), b.arrivingAt(4));
        assertEquals(PackedRange.pack(1,4), b.arrivingAt(1));
        assertEquals(PackedRange.pack(4,5), b.arrivingAt(9));
        assertEquals(PackedRange.pack(5,6), b.arrivingAt(2));
        assertEquals(PackedRange.pack(6,7), b.arrivingAt(8));
        assertEquals(PackedRange.pack(7,9), b.arrivingAt(7));
    }

    @Test
    public void testMinuteBetween() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 01 ").append("09 ");
        s.append("00 02 ").append("00 02 ").append("08 ");
        s.append("00 03 ").append("00 03 ").append("07 ");
        s.append("00 04 ").append("00 04 ").append("06 ");
        s.append("00 05 ").append("00 05 ").append("05 ");
        s.append("00 06 ").append("00 06 ").append("04 ");
        s.append("00 07 ").append("00 07 ").append("03 ");
        s.append("00 08 ").append("00 08 ").append("02 ");
        s.append("00 09 ").append("00 09 ").append("01 ");
        s.append("00 0A ").append("00 0A ").append("00");

        byte[] bytes = hexFormat.parseHex(s);

        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        for(int i = 1 ; i < 11 ; i++){
            assertEquals(10 - i, b.minutesBetween(i, i));
            int finalI = i;
            assertThrows(NoSuchElementException.class, ()->b.minutesBetween(finalI, 11-finalI));
        }
    }

    @Test
    public void verifIndexOutOfBoundsException(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("");

        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertEquals(0, b.size());
        assertThrows(IndexOutOfBoundsException.class, ()-> b.depStationId(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.minutes(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.arrivingAt(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.minutesBetween(1,1));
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
        s.append("00 AF 00");

        byte[] bytes = hexFormat.parseHex(s);

        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertEquals(7, b.size());

    }

    @Test
    public void sizeTest2() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("");

        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));
        assertEquals(0, b.size());

    }

    @Test
    public void sizeTest3() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 00 00 00 00 00 00 00");

        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));
        assertEquals(2, b.size());

    }

    @Test
    public void sizeTest4() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00");

        assertThrows(IllegalArgumentException.class, ()->{
            BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));
            assertEquals(1, b.size());
        });
    }



    @Test
    public void depStationIdTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("00 07 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStationId(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStationId(12);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStationId(Integer.MIN_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStationId(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStationId(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.depStationId(2685875);
        });

    }

    @Test
    public void depStationIdTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("CC 07 ").append("00 08 ").append("05 ");
        s.append("0F 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertEquals(1, b.depStationId(0));
        assertEquals(2, b.depStationId(1));
        assertEquals(3, b.depStationId(2));
        assertEquals(16*16*16*12+16*16*12+7, b.depStationId(4));
        assertEquals(16*16*15+8, b.depStationId(5));
        assertEquals(8, b.depStationId(7));

    }

    /*
    uses a getter arrstationid
    @Test
    public void arrStationIdTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("00 07 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStationId(Integer.MIN_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStationId(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStationId(12);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStationId(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStationId(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrStationId(2685875);
        });

    }

    @Test
    public void arrStationIdTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("CC 07 ").append("A0 08 ").append("05 ");
        s.append("0F 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("ba 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertEquals(4, b.arrStationId(0));
        assertEquals(1, b.arrStationId(1));
        assertEquals(1, b.arrStationId(2));
        assertEquals(16*16*16*10+8, b.arrStationId(4));
        assertEquals(8, b.arrStationId(5));
        assertEquals(16*16*16*11+16*16*10+8, b.arrStationId(7));

    }*/


    @Test
    public void minutesTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("00 07 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.minutes(Integer.MIN_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.minutes(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.minutes(12);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.minutes(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.minutes(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.minutes(2685875);
        });

    }

    @Test
    public void minutesTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("CC 07 ").append("A0 08 ").append("FF ");
        s.append("0F 08 ").append("00 08 ").append("A5 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("ba 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("00");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertEquals(9, b.minutes(0));
        assertEquals(8, b.minutes(1));
        assertEquals(7, b.minutes(2));
        assertEquals(16*15+15, b.minutes(4));
        assertEquals(10*16+5, b.minutes(5));
        assertEquals(5, b.minutes(7));
        assertEquals(0, b.minutes(11));

    }




    @Test
    public void arrivingAtTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("00 07 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrivingAt(Integer.MIN_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrivingAt(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrivingAt(12);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrivingAt(11);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrivingAt(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrivingAt(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.arrivingAt(2685875);
        });

    }

    @Test
    public void arrivingAtTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("CC 07 ").append("00 08 ").append("FF ");
        s.append("0F 08 ").append("00 08 ").append("A5 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("00");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertEquals(0, b.arrivingAt(0));
        assertEquals(PackedRange.pack(1,4), b.arrivingAt(1));
        assertEquals(0, b.arrivingAt(2));
        assertEquals(PackedRange.pack(0,1), b.arrivingAt(4));
        assertEquals(0, b.arrivingAt(5));
        assertEquals(PackedRange.pack(4,10), b.arrivingAt(8));
        assertEquals(PackedRange.pack(10,12), b.arrivingAt(10));

    }

    /*
    uses a getter getIntervalles
    @Test
    public void getIntervallesTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("CC 07 ").append("00 08 ").append("FF ");
        s.append("0F 08 ").append("00 08 ").append("A5 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("00");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));


        StringBuilder s2 = new StringBuilder();
        s2.append("00 01 ").append("00 04 ").append("09 ");
        s2.append("00 02 ").append("00 01 ").append("08 ");
        s2.append("00 03 ").append("00 01 ").append("07 ");
        s2.append("00 04 ").append("00 01 ").append("06 ");
        s2.append("CC 07 ").append("00 08 ").append("FF ");
        s2.append("0F 08 ").append("00 08 ").append("A5 ");
        s2.append("00 08 ").append("00 08 ").append("05 ");
        s2.append("00 08 ").append("00 08 ").append("05 ");
        s2.append("00 08 ").append("AA 08 ").append("05 ");
        s2.append("00 08 ").append("AA 08 ").append("05 ");
        s2.append("00 08 ").append("FF 0A ").append("05 ");
        s2.append("00 08 ").append("FF CA ").append("00");

        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedTransfers b2 = new BufferedTransfers(ByteBuffer.wrap(bytes2));

        StringBuilder s3 = new StringBuilder();
        byte[] bytes3 = hexFormat.parseHex(s3);
        BufferedTransfers b3 = new BufferedTransfers(ByteBuffer.wrap(bytes3));


        StringBuilder s4 = new StringBuilder();
        s4.append("00 01 ").append("00 04 ").append("09 ");
        s4.append("00 02 ").append("00 01 ").append("08 ");
        s4.append("00 03 ").append("00 01 ").append("07 ");
        s4.append("00 04 ").append("00 bb ").append("06 ");
        s4.append("CC 07 ").append("00 08 ").append("FF ");
        s4.append("0F 08 ").append("00 08 ").append("A5 ");
        s4.append("00 08 ").append("00 08 ").append("05 ");
        s4.append("00 08 ").append("00 CA ").append("05 ");
        s4.append("00 08 ").append("00 CA ").append("05 ");
        s4.append("00 08 ").append("00 0D ").append("05 ");
        s4.append("00 08 ").append("0F DD ").append("05 ");
        s4.append("00 08 ").append("10 0A ").append("00");

        byte[] bytes4 = hexFormat.parseHex(s4);
        BufferedTransfers b4 = new BufferedTransfers(ByteBuffer.wrap(bytes4));


        assertEquals(11, b.getIntervalles().length);
        for(int i = 5 ; i<8 ; i++){
            assertEquals(0, b.getIntervalles()[i]);
        }

        assertEquals(16*16*16*15+16*16*15+12*16+11, b2.getIntervalles().length);
        for(int i = 16*16*16*10+16*16*10+9 ; i<16*16*16*15+16*16*15+10 ; i++){
            assertEquals(0, b2.getIntervalles()[i]);
        }
        for(int i = 9 ; i<16*16*16*10+16*16*10+8 ; i++){
            assertEquals(0, b2.getIntervalles()[i]);
        }

        assertEquals(0, b3.getIntervalles().length);

        assertEquals(16*16*16*1+10+1, b4.getIntervalles().length);
        assertEquals(PackedRange.pack(4,7), b4.getIntervalles()[8]);
        assertEquals(PackedRange.pack(10,11), b4.getIntervalles()[16*16*15+16*13+13]);
        assertEquals(PackedRange.pack(11,12), b4.getIntervalles()[1*16*16*16+10]);


        assertEquals(b4.arrivingAt(8), b4.getIntervalles()[8]);
        assertEquals(b4.arrivingAt(16*16*15+16*13+13), b4.getIntervalles()[16*16*15+16*13+13]);
        assertEquals(b4.arrivingAt(1*16*16*16+10), b4.getIntervalles()[1*16*16*16+10]);


    }*/



    @Test
    public void minutesBetweenTest1(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("00 07 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        assertThrows(NoSuchElementException.class, ()->{
            b.minutesBetween(Integer.MIN_VALUE, 1);
        });
        assertThrows(NoSuchElementException.class, ()->{
            b.minutesBetween(Integer.MAX_VALUE, 1);
        });
//        assertThrows(NoSuchElementException.class, ()->{
//            b.minutesBetween(1, Integer.MIN_VALUE);
//        });
//        assertThrows(NoSuchElementException.class, ()->{
//            b.minutesBetween(1,Integer.MAX_VALUE);
//        });
//        assertThrows(NoSuchElementException.class, ()->{
//            b.minutesBetween(Integer.MAX_VALUE, Integer.MIN_VALUE);
//        });
//        assertThrows(NoSuchElementException.class, ()->{
//            b.minutesBetween(Integer.MIN_VALUE,Integer.MAX_VALUE);
//        });
        assertThrows(NoSuchElementException.class, ()->{
            b.minutesBetween(12, 1);
        });
        assertThrows(NoSuchElementException.class, ()->{
            b.minutesBetween(-1, 1);
        });
        assertThrows(NoSuchElementException.class, ()->{
            b.minutesBetween(-13596, 1);
        });
        assertThrows(NoSuchElementException.class, ()->{
            b.minutesBetween(2685875, 1);
        });
        assertThrows(NoSuchElementException.class, ()->{
            b.minutesBetween(5, 6);
        });

    }

    @Test
    public void minutesBetweenTest2(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 01 ").append("00 04 ").append("09 ");
        s.append("00 02 ").append("00 01 ").append("08 ");
        s.append("00 03 ").append("00 01 ").append("07 ");
        s.append("00 04 ").append("00 01 ").append("06 ");
        s.append("CC 07 ").append("A0 08 ").append("FF ");
        s.append("0F 08 ").append("00 08 ").append("A5 ");
        s.append("00 08 ").append("00 08 ").append("05 ");
        s.append("00 08 ").append("ba 08 ").append("05 ");
        s.append("00 08 ").append("40 08 ").append("05 ");
        s.append("00 08 ").append("50 08 ").append("05 ");
        s.append("00 08 ").append("00 0A ").append("05 ");
        s.append("00 08 ").append("00 bA ").append("00");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTransfers b = new BufferedTransfers(ByteBuffer.wrap(bytes));

        StringBuilder s2 = new StringBuilder();
        byte[] bytes2 = hexFormat.parseHex(s2);
        BufferedTransfers b2 = new BufferedTransfers(ByteBuffer.wrap(bytes2));

        assertEquals(9, b.minutesBetween(1,4));
        assertEquals(6, b.minutesBetween(4,1));
        assertEquals(5, b.minutesBetween(8,0xA));
        assertEquals(5, b.minutesBetween(8,10));

        assertThrows(IndexOutOfBoundsException.class, ()-> b2.minutesBetween(1,1));


    }




















}
