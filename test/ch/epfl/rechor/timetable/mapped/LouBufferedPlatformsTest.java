package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

/**
 * A journey is a public and immutable record that represents a journey containing multiple legs.
 *
 * @author Louis Daffaud (392694)
 */
public class LouBufferedPlatformsTest {

    private final HexFormat hexFormat = HexFormat.ofDelimiter(" ");

    @Test
    void BufferedPlatfoemTestOnGivenExample() {
        List<String> stringList = List.of("1", "70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");

        byte[] bytes = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 00 00 01");

        ByteBuffer BB = ByteBuffer.wrap(bytes);
        BufferedPlatforms s1 = new BufferedPlatforms(stringList, BB);

        Assertions.assertAll(
                () -> Assertions.assertEquals("1", s1.name(0)),
                () -> Assertions.assertEquals("70", s1.name(1)),
                () -> Assertions.assertEquals("1", s1.name(2)),
                () -> Assertions.assertEquals(0, s1.stationId(0)),
                () -> Assertions.assertEquals(0, s1.stationId(1)),
                () -> Assertions.assertEquals(1, s1.stationId(2))
        );
    }
    @Test
    void BufferedPlatformsOnNonTrivialInput(){

        List<String> stringList = List.of("1", "70", "Anet", "Ins", "72", "Lausanne","Losanna", "Pal", "Ren", "Palézieux", "Renens", "Crissier", "Genève" ,"Geneva", "114", "34", "123456");
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 ff" +
                " 00 00 00 00" +
                " 00 01 ff ff" +
                " 00 04 11 11" +
                " 00 0e 00 04" +
                " 00 0f 69 69" +
                " 00 10 12 34");

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        BufferedPlatforms sA = new BufferedPlatforms(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertEquals("1", sA.name(0)),
                ()-> Assertions.assertEquals(255, sA.stationId(0)),

                ()-> Assertions.assertEquals("1", sA.name(1)),
                ()-> Assertions.assertEquals(0, sA.stationId(1)),

                ()-> Assertions.assertEquals("70", sA.name(2)),
                ()-> Assertions.assertEquals(65535, sA.stationId(2)),

                ()-> Assertions.assertEquals("72", sA.name(3)),
                ()-> Assertions.assertEquals(4369, sA.stationId(3)),

                ()-> Assertions.assertEquals("114", sA.name(4)),
                ()-> Assertions.assertEquals(4, sA.stationId(4)),

                ()-> Assertions.assertEquals("34", sA.name(5)),
                ()-> Assertions.assertEquals(26985, sA.stationId(5)),

                ()-> Assertions.assertEquals("123456", sA.name(6)),
                ()-> Assertions.assertEquals(4660, sA.stationId(6))
        );
    }

    @Test
    void BufferedPlatformsSize(){

        List<String> stringList1 = List.of("1", "70", "Anet", "Ins", "72", "Lausanne","Losanna", "Pal", "Ren", "Palézieux", "Renens", "Crissier", "Genève" ,"Geneva", "114", "34", "123456");
        List<String> stringList2 = List.of("1", "70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");

        byte[] bytes1 = hexFormat.parseHex("00 00 00 ff" +
                " 00 00 00 00" +
                " 00 01 ff ff" +
                " 00 04 11 11" +
                " 00 0e 00 04" +
                " 00 0f 69 69" +
                " 00 10 12 34");
        byte[] bytes2 = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 00 00 01");


        ByteBuffer BB1= ByteBuffer.wrap(bytes1);
        ByteBuffer BB2= ByteBuffer.wrap(bytes2);


        BufferedPlatforms sA1 = new BufferedPlatforms(stringList1, BB1);
        BufferedPlatforms sA2 = new BufferedPlatforms(stringList2, BB2);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(3, sA2.size()),
                ()-> Assertions.assertEquals(7, sA1.size())
        );
    }

    @Test
    void BufferedPlatformsException(){

        List<String> stringList1 = List.of("1", "70", "Anet", "Ins", "72", "Lausanne","Losanna", "Pal", "Ren", "Palézieux", "Renens", "Crissier", "Genève" ,"Geneva", "114", "34", "123456");
        List<String> stringList2 = List.of("1", "70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");

        byte[] bytes1 = hexFormat.parseHex("00 00 00 ff" +
                " 00 00 00 00" +
                " 00 01 ff ff" +
                " 00 04 11 11" +
                " 00 0e 00 04" +
                " 00 0f 69 69" +
                " 00 10 12 34");
        byte[] bytes2 = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 00 00 01");


        ByteBuffer BB1= ByteBuffer.wrap(bytes1);
        ByteBuffer BB2= ByteBuffer.wrap(bytes2);


        BufferedPlatforms sA1 = new BufferedPlatforms(stringList1, BB1);
        BufferedPlatforms sA2 = new BufferedPlatforms(stringList2, BB2);

        Assertions.assertAll(
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sA1.name(7)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class,()-> sA1.name(-1)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class,()-> sA1.name(12)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class,()-> sA1.name(-42)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class,()-> sA1.name(-255)),

                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sA2.name(3)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class,()-> sA2.name(-1)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class,()-> sA2.name(7)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class,()-> sA2.name(-42)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class,()-> sA2.name(-255))
        );
    }
}
