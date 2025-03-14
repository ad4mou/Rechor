package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyBufferedPlatformsTest {
    // 2.6.2 orgin test
    public List a = List.of("1","70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");
    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    byte[] bytes = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 00 00 01");
    ByteBuffer b = ByteBuffer.wrap(bytes);

    public List z = List.of("A","B","C","D","Paris","Marseille","Lille","Lyon","New York","Paname","NY","Parigi");
    HexFormat hexFormat2 = HexFormat.ofDelimiter(" ");
    byte[] bytes2 = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 02 00 02");
    ByteBuffer y = ByteBuffer.wrap(bytes2);


    @Test
    void V2name() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("1",c.name(0));
    }
    @Test
    void V2name2() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("70",c.name(1));
    }
    @Test
    void V2name3() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("1",c.name(2));
    }

    @Test
    void V2stationId() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(0,c.stationId(0));
    }
    @Test
    void V2stationId2() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(0,c.stationId(1));
    }

    @Test
    void V2stationId3() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(1,c.stationId(2));
    }

    @Test
    void V2size() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(3,c.size());
    }


    @Test
    void name() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals("A",c.name(0));
    }
    @Test
    void name2() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals("B",c.name(1));
    }
    @Test
    void name3() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals("C",c.name(2));
    }

    @Test
    void stationId() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals(0,c.stationId(0));
    }
    @Test
    void stationId2() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals(0,c.stationId(1));
    }

    @Test
    void stationId3() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals(2,c.stationId(2));
    }

    @Test
    void size() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals(3,c.size());
    }

    @Test
    void size2() {
        List u = List.of("A","B","C","D","Paris","Marseille","Lille","Lyon","New York","Paname","NY","Parigi");
        HexFormat hexFormat2 = HexFormat.ofDelimiter(" ");
        byte[] bytes2 = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 02 00 02 00 01 00 01 00 02 00 01");
        ByteBuffer y = ByteBuffer.wrap(bytes2);
        BufferedPlatforms c = new BufferedPlatforms(u,y);
        assertEquals(5,c.size());
    }

    //Big Example

    List<String> Table = List.of("1","70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux",
            "A","B","C","D","Paris","Marseille","Lille","Lyon","New York","Paname","15", "Parigi", "Genève", "Geneva",
            "Londres", "London", "Nueva York", "Venise", "38", "Venezia", "Bruxelles", "47", "Brussel", "Rome", "Roma");


    BufferedPlatforms sa = new BufferedPlatforms(Table,
            ByteBuffer.wrap(hexFormat.parseHex(
                    "00 00 00 00 00 01 00 00 00 07 00 01 00 08 00 01 00 09 00 01 00 0a 00 01 " +
                            "00 11 00 02 00 19 00 03 00 1c 00 04")));

    @Test
    void nameWorksWithBigExample(){
        assertAll(
                () -> assertEquals("1", sa.name(0)),
                () -> assertEquals("70", sa.name(1)),
                () -> assertEquals("A", sa.name(2)),
                () -> assertEquals("B", sa.name(3)),
                () -> assertEquals("C", sa.name(4)),
                () -> assertEquals("D", sa.name(5)),
                () -> assertEquals("15", sa.name(6)),
                () -> assertEquals("38", sa.name(7)),
                () -> assertEquals("47", sa.name(8)));
    }


    @Test
    void stationIdWorksWithBigExample(){
        assertAll(
                () -> assertEquals(0 , sa.stationId(0)),
                () -> assertEquals(0 , sa.stationId(1)),
                () -> assertEquals(1 , sa.stationId(2)),
                () -> assertEquals(1 , sa.stationId(3)),
                () -> assertEquals(1 , sa.stationId(4)),
                () -> assertEquals(1 , sa.stationId(5)),
                () -> assertEquals(2 , sa.stationId(6)),
                () -> assertEquals(3 , sa.stationId(7)),
                () -> assertEquals(4 , sa.stationId(8))
        );

    }
    @Test
    void sizeWorksWithBigExample(){
        assertEquals(9, sa.size());
    }

    @Test
    void throwsWithBigExample() {
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.name(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.name(1500);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.name(9);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.name(10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.name(100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationId(-12);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationId(504);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationId(11);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationId(108);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationId(100);
                })
        );
    }
}