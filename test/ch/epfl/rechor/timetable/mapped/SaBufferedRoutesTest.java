package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.sql.SQLOutput;
import java.util.HexFormat;

import static ch.epfl.rechor.journey.Vehicle.*;
import static ch.epfl.rechor.timetable.mapped.SaBufferedTripsTest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SaBufferedRoutesTest {
    @Test
    public void routes() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        s.append("00 00 00 ");
        s.append("00 01 01 ");
        s.append("00 02 02 ");
        s.append("00 03 03 ");
        s.append("00 04 04 ");
        s.append("00 05 05 ");
        s.append("00 06 06 ");
        s.append("00 07 00");

        byte[] bytes = hexFormat.parseHex(s);

        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));

        assertEquals(8, b.size());
        for(int i = 0 ; i < b.size() ; i++) {
            assertEquals(stringTable().get(i), b.name(i));
            assertEquals(ALL.get(i%ALL.size()).name(), b.vehicle(i).name());
        }
    }

    @Test
    public void verifIndexOutOfBoundsException(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        StringBuilder s = new StringBuilder();
        byte[] bytes = hexFormat.parseHex(s);

        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));

        assertEquals(0, b.size());
        assertThrows(IndexOutOfBoundsException.class, ()-> b.vehicle(1));
        assertThrows(IndexOutOfBoundsException.class, ()-> b.name(1));
    }



    @Test
    public void sizeTest1() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01 00 02 01");

        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));

        assertEquals(23, b.size());

    }

    @Test
    public void sizeTest2() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(0, b.size());

    }

    @Test
    public void sizeTest3() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(1, b.size());

    }

    @Test
    public void sizeTest4() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 00");
        assertThrows(IllegalArgumentException.class, ()->{
            BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
            assertEquals(1, b.size());
        });
    }

    @Test
    public void vehicleTest1() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 01 25 31 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(TRAM, b.vehicle(0));
    }

    @Test
    public void vehicleTest2() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 01 25 01 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(METRO, b.vehicle(1));
    }

    @Test
    public void vehicleTest3() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 01 25 31 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(TRAIN, b.vehicle(2));
    }

    @Test
    public void vehicleTest4() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 03 01 25 31 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(BUS, b.vehicle(0));
    }

    @Test
    public void vehicleTest5() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 01 25 04 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(FERRY, b.vehicle(1));
    }

    @Test
    public void vehicleTest6() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 05 01 25 31 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(AERIAL_LIFT, b.vehicle(0));
    }

    @Test
    public void vehicleTest7() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 01 25 06 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertEquals(FUNICULAR, b.vehicle(1));
    }

    @Test
    public void vehicleTest8() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 01 25 06 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertThrows(IndexOutOfBoundsException.class , ()->{
            b.vehicle(35);
        });
    }

    @Test
    public void vehicleTest9() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 01 25 12 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertThrows(IndexOutOfBoundsException.class , ()->{
            b.vehicle(1);
        });
    }

    @Test
    public void vehicleTest10() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 07 01 25 12 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertThrows(IndexOutOfBoundsException.class , ()->{
            b.vehicle(0);
        });
    }

    @Test
    public void vehicleTest11() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 07 01 25 12 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertThrows(IndexOutOfBoundsException.class , ()->{
            b.vehicle(Integer.MIN_VALUE);
        });
    }

    @Test
    public void vehicleTest12() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 07 01 25 12 02 15 02 15 45 06");
        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));
        assertThrows(IndexOutOfBoundsException.class , ()->{
            b.vehicle(Integer.MAX_VALUE);
        });
    }


    @Test
    public void nameTest1() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex(
                "00 0A 00 " +
                        "04 00 04 " +
                        "00 03 00 " +
                        "06 00 04 " +
                        "00 02 00");

        BufferedRoutes b = new BufferedRoutes(stringTable(), ByteBuffer.wrap(bytes));

        assertEquals("Berne", b.name(0));
        assertEquals("Ins", b.name(2));
        assertEquals("Anet", b.name(4));


        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.name(1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.name(-1);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.name(-1256);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.name(4684);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.name(5);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.name(Integer.MAX_VALUE);
        });
        assertThrows(IndexOutOfBoundsException.class, ()->{
            b.name(Integer.MIN_VALUE);
        });
    }

    @Test
    public void nameTest2() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex(
                "00 0A 00 " +
                        "00 00 04 " +
                        "00 03 00 " +
                        "00 05 04 " +
                        "00 02 00");
        BufferedRoutes b = new BufferedRoutes(stringTable2POKEMON(), ByteBuffer.wrap(bytes));

        assertEquals("CRLF", b.name(0));
        assertEquals("1", b.name(1));
        assertEquals("Ins", b.name(2));
        assertEquals("POKEMON", b.name(3));
    }

    @Test
    public void nameTest3() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex(
                "00 0A 00 " +
                        "00 00 04 " +
                        "00 03 00 " +
                        "00 05 04 " +
                        "00 02 00");
        BufferedRoutes b = new BufferedRoutes(stringTable3POKEMON(), ByteBuffer.wrap(bytes));

        assertEquals("11", b.name(0));
        assertEquals("1", b.name(1));
        assertEquals("4", b.name(2));
        assertEquals("6", b.name(3));
    }

    @Test
    public void nameTest4() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex(
                "00 0A 00 " +
                        "00 00 04 " +
                        "00 03 00 " +
                        "00 05 04 " +
                        "00 02 00");
        BufferedRoutes b = new BufferedRoutes(stringTable4POKEMON(), ByteBuffer.wrap(bytes));

        assertEquals("POKEMON", b.name(0));
        assertEquals("GOBOU_________________________________________________________", b.name(1));
        assertEquals("BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB", b.name(2));
        assertEquals("DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD", b.name(3));
    }


}
