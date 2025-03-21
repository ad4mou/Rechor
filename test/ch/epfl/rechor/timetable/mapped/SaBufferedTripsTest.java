package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SaBufferedTripsTest {
    public static List<String> stringTable(){
        List<String> list = new ArrayList<>();
        list.add("1");
        list.add("70");
        list.add("Anet");
        list.add("Ins");
        list.add("Lausanne");
        list.add("Losanna");
        list.add("Palézieux");
        list.add("Genève");
        list.add("Zurich");
        list.add("Bâle");
        list.add("Berne");

        return list;
    }

    public static List<String> stringTable2POKEMON(){
        List<String> list = new ArrayList<>();
        list.add("1");
        list.add("70");
        list.add("\n\n");
        list.add("Ins");
        list.add("");
        list.add("POKEMON");
        list.add("Palézieux");
        list.add("FANTOMINUS");
        list.add("Zurich");
        list.add("OIFEHUIODZODIUAIOZD");
        list.add("CRLF");

        return list;
    }
    public static List<String> stringTable3POKEMON(){
        List<String> list = new ArrayList<>();
        list.add("1");
        list.add("2");
        list.add("3");
        list.add("4");
        list.add("5");
        list.add("6");
        list.add("7");
        list.add("8");
        list.add("9");
        list.add("10");
        list.add("11");

        return list;
    }

    public static List<String> stringTable4POKEMON(){
        List<String> list = new ArrayList<>();
        list.add("GOBOU_________________________________________________________");
        list.add("PIKACHU");
        list.add("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
        list.add("BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB");
        list.add("Lausanne");
        list.add("DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD");
        list.add("Palézieux");
        list.add("\r\r\r\r\r\r");
        list.add("Zurich");
        list.add("\\n\\r\\n");
        list.add("POKEMON");

        return list;
    }
    @Test
    public void trips() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 00 00 ");
        s.append("00 19 00 01 ");
        s.append("00 32 00 02 ");
        s.append("00 4B 00 03 ");
        s.append("00 64 00 04 ");
        s.append("00 7D 00 05 ");
        s.append("00 96 00 06 ");
        s.append("00 AF 00 07");

        byte[] bytes = hexFormat.parseHex(s);

        BufferedTrips b = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes));
        for(int i = 0 ; i < b.size() ; i++) {
            assertEquals(i*25, b.routeId(i));
            assertEquals(stringTable().get(i), b.destination(i));
        }
    }

    @Test
    public void verifIndexOutOfBoundsException(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("");

        BufferedTrips b = new BufferedTrips(stringTable4POKEMON(), ByteBuffer.wrap(bytes));

        assertEquals(0, b.size());
        assertThrows(IndexOutOfBoundsException.class, ()-> b.routeId(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.destination(1));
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
        s.append("00 AF 00 07");

        byte[] bytes = hexFormat.parseHex(s);
        BufferedTrips b = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes));

        assertEquals(8, b.size());

    }

    @Test
    public void sizeTest2() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("");
        BufferedTrips b = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(0, b.size());

    }

    @Test
    public void sizeTest3() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 00");
        BufferedTrips b = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(1, b.size());

    }

    @Test
    public void sizeTest4() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00");
        assertThrows(IllegalArgumentException.class, ()->{
            BufferedTrips b = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes));
            assertEquals(1, b.size());
        });
    }

    @Test
    public void routeIdTest1(){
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
        BufferedTrips b = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes));


        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.routeId(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.routeId(9);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.routeId(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.routeId(-13596);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.routeId(2685875);
        });

    }

    @Test
    public void routeIdTest2(){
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
        BufferedTrips b = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes));

        assertEquals(0, b.routeId(0));
        assertEquals(16 + 9, b.routeId(1));
        assertEquals(3*16 + 2, b.routeId(2));
        assertEquals(4*16 + 11, b.routeId(3));
        assertEquals(6*16 + 4, b.routeId(4));
        assertEquals(7*16 + 13, b.routeId(5));
        assertEquals(9*16 + 6, b.routeId(6));
        assertEquals(10 * 16 + 15, b.routeId(7));
        assertEquals(15*16*16*16 + 15*16*16 + 15*16 + 15, b.routeId(8));


    }




    @Test
    public void destinationTest1() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex(
                "00 0A 00 04 " +
                        "00 00 A0 05 " +
                        "00 03 00 00 " +
                        "00 05 00 0A " +
                        "00 02 00 07");

        BufferedTrips b = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes));

        assertEquals("Lausanne", b.destination(0));
        assertEquals("1", b.destination(2));
        assertEquals("Genève", b.destination(4));


        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.destination(1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.destination(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.destination(-1256);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.destination(4684);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.destination(5);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.destination(Integer.MAX_VALUE);
        });

        assertThrows(IllegalArgumentException.class, ()->{
            byte[] bytes2 = hexFormat.parseHex(
                    "00 0A 00 04 " +
                            "00 00 04 05 " +
                            "00 03 00 00 " +
                            "00 05 04 AB " +
                            "00 02 00 07 00");

            BufferedTrips b2 = new BufferedTrips(stringTable(), ByteBuffer.wrap(bytes2));

        });
    }

    @Test
    public void destinationTest2() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex(
                "00 0A 00 04 " +
                        "00 00 00 05 " +
                        "00 03 00 00 " +
                        "00 05 00 0a " +
                        "00 02 00 07");
        BufferedTrips b = new BufferedTrips(stringTable2POKEMON(), ByteBuffer.wrap(bytes));

        assertEquals("", b.destination(0));
        assertEquals("POKEMON", b.destination(1));
        assertEquals("1", b.destination(2));
        assertEquals("CRLF", b.destination(3));
    }

    @Test
    public void destinationTest3() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex(
                "00 0A 00 04 " +
                        "00 00 00 05 " +
                        "00 03 00 00 " +
                        "00 05 00 0a " +
                        "00 02 00 07");
        BufferedTrips b = new BufferedTrips(stringTable3POKEMON(), ByteBuffer.wrap(bytes));

        assertEquals("5", b.destination(0));
        assertEquals("6", b.destination(1));
        assertEquals("1", b.destination(2));
        assertEquals("11", b.destination(3));
    }

    @Test
    public void destinationTest4() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex(
                "00 0A 00 04 " +
                        "00 00 00 05 " +
                        "00 03 00 00 " +
                        "00 05 00 0a " +
                        "00 02 00 07");
        BufferedTrips b = new BufferedTrips(stringTable4POKEMON(), ByteBuffer.wrap(bytes));

        assertEquals("Lausanne", b.destination(0));
        assertEquals("DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD", b.destination(1));
        assertEquals("GOBOU_________________________________________________________", b.destination(2));
        assertEquals("POKEMON", b.destination(3));
    }
}
