package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;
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
public class LouBufferedStationsTest {

    private final HexFormat hexFormat = HexFormat.ofDelimiter(" ");

    @Test
    void BufferedStationsTestOnGivenExample(){

        List<String> stringList = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Palézieux");

        byte[] bytes = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        Stations s1 = new BufferedStations(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertEquals("Lausanne",s1.name(0)),
                ()-> Assertions.assertEquals("Palézieux",s1.name(1)),
                ()-> Assertions.assertEquals(79088148 * StrictMath.scalb((double)360,-32),s1.longitude(0)),
                ()-> Assertions.assertEquals(81579026 * StrictMath.scalb((double)360,-32),s1.longitude(1)),
                ()-> Assertions.assertEquals(554966945 * StrictMath.scalb((double)360,-32),s1.latitude(0)),
                ()-> Assertions.assertEquals(555276803 * StrictMath.scalb((double)360,-32),s1.latitude(1))
        );
    }

    @Test
    void BufferedStationsTestOnNonTrivialInput(){

        List<String> stringList = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Palézieux", "Renens", "Crissier", "Genève" ,"Geneva");

        byte[] bytes = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1" +
                " 00 09 04 ab cd ef 21 21 21 21" +//long = 78368239, lat = 555819297
                " 00 02 12 34 56 78 98 76 54 32" +//long = 305419896, lat = -1737075662
                " 00 06 aa bb cc dd ee dd cc bb" +//long = -1430532899, lat =-287454021
                " 00 08 11 11 11 11 22 22 22 22" +//long = 286331153, lat = 572662306
                " 00 07 33 33 33 33 44 44 44 44");//long = 858993459, lat = 1145324612

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        Stations s1 = new BufferedStations(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertEquals("Lausanne",s1.name(0)),
                ()-> Assertions.assertEquals(79088148 * Math.scalb((double)360,-32),s1.longitude(0)),
                ()-> Assertions.assertEquals(554966945 * Math.scalb((double)360,-32),s1.latitude(0)),
                ()-> Assertions.assertEquals("Genève",s1.name(1)),
                ()-> Assertions.assertEquals(78368239 * Math.scalb((double)360,-32),s1.longitude(1)),
                ()-> Assertions.assertEquals(555819297 * Math.scalb((double)360,-32),s1.latitude(1)),

                ()-> Assertions.assertEquals("Anet",s1.name(2)),
                ()-> Assertions.assertEquals(305419896 * Math.scalb((double)360,-32),s1.longitude(2)),
                ()-> Assertions.assertEquals(-1737075662 * Math.scalb((double)360,-32),s1.latitude(2)),

                ()-> Assertions.assertEquals("Palézieux",s1.name(3)),
                ()-> Assertions.assertEquals(-1430532899 * Math.scalb((double)360,-32),s1.longitude(3)),
                ()-> Assertions.assertEquals(-287454021 * Math.scalb((double)360,-32),s1.latitude(3)),

                ()-> Assertions.assertEquals("Crissier",s1.name(4)),
                ()-> Assertions.assertEquals(286331153 * Math.scalb((double)360,-32),s1.longitude(4)),
                ()-> Assertions.assertEquals(572662306 * Math.scalb((double)360,-32),s1.latitude(4)),

                ()-> Assertions.assertEquals("Renens",s1.name(5)),
                ()-> Assertions.assertEquals(858993459 * Math.scalb((double)360,-32),s1.longitude(5)),
                ()-> Assertions.assertEquals(1145324612 * Math.scalb((double)360,-32),s1.latitude(5))
        );
    }

    @Test
    void BufferedStationsTestEdgeCases(){

        List<String> stringList = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Genève");

        byte[] bytes = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1" +
                " 00 06 04 ab cd ef 21 21 21 21" +//long = 78368239, lat = 555819297
                " 00 02 ff ff ff ff ff ff ff ff" +
                " 00 02 7f ff ff ff 7f ff ff ff" +
                " 00 04 80 00 00 00 80 00 00 00");

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        Stations s1 = new BufferedStations(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertEquals("Lausanne",s1.name(0)),
                ()-> Assertions.assertEquals(79088148 * Math.scalb((double)360,-32),s1.longitude(0)),
                ()-> Assertions.assertEquals(554966945 * Math.scalb((double)360,-32),s1.latitude(0)),

                ()-> Assertions.assertEquals("Genève",s1.name(1)),
                ()-> Assertions.assertEquals(78368239 * Math.scalb((double)360,-32),s1.longitude(1)),
                ()-> Assertions.assertEquals(555819297 * Math.scalb((double)360,-32),s1.latitude(1)),

                ()-> Assertions.assertEquals("Anet",s1.name(2)),
                ()-> Assertions.assertEquals(-1 * Math.scalb((double)360,-32),s1.longitude(2)),
                ()-> Assertions.assertEquals(-1 * Math.scalb((double)360,-32),s1.latitude(2)),

                ()-> Assertions.assertEquals("Anet",s1.name(3)),
                ()-> Assertions.assertEquals(Integer.MAX_VALUE * Math.scalb((double)360,-32),s1.longitude(3)),
                ()-> Assertions.assertEquals(Integer.MAX_VALUE * Math.scalb((double)360,-32),s1.latitude(3)),

                ()-> Assertions.assertEquals("Lausanne",s1.name(4)),
                ()-> Assertions.assertEquals(Integer.MIN_VALUE * Math.scalb((double)360,-32),s1.longitude(4)),
                ()-> Assertions.assertEquals(Integer.MIN_VALUE * Math.scalb((double)360,-32),s1.latitude(4))
        );
    }

    @Test
    void BufferedStationsTestEdgeCases2(){

        List<String> stringList = List.of("Genève");

        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 04 b6 ca 14 21 14 1f a1");

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        Stations s1 = new BufferedStations(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertEquals("Genève",s1.name(0)),
                ()-> Assertions.assertEquals(79088148 * Math.scalb((double)360,-32),s1.longitude(0)),
                ()-> Assertions.assertEquals(554966945 * Math.scalb((double)360,-32),s1.latitude(0))
        );
    }

    @Test
    void BufferedStationsTestSize(){
        List<String> stringList1 = List.of("Genève");
        List<String> stringList2 = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Genève");
        List<String> stringList3 = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Palézieux", "Renens", "Crissier", "Genève" ,"Geneva");

        byte[] bytes1 = hexFormat.parseHex("00 00 04 b6 ca 14 21 14 1f a1");
        byte[] bytes2 = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1" +
                " 00 06 04 ab cd ef 21 21 21 21" +//long = 78368239, lat = 555819297
                " 00 02 ff ff ff ff ff ff ff ff" +
                " 00 02 7f ff ff ff 7f ff ff ff" +
                " 00 04 80 00 00 00 80 00 00 00");
        byte[] bytes3 = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1" +
                " 00 09 04 ab cd ef 21 21 21 21" +//long = 78368239, lat = 555819297
                " 00 02 12 34 56 78 98 76 54 32" +//long = 305419896, lat = -1737075662
                " 00 06 aa bb cc dd ee dd cc bb" +//long = -1430532899, lat =-287454021
                " 00 08 11 11 11 11 22 22 22 22" +//long = 286331153, lat = 572662306
                " 00 07 33 33 33 33 44 44 44 44");//long = 858993459, lat = 1145324612

        ByteBuffer BB1 = ByteBuffer.wrap(bytes1);
        ByteBuffer BB2  = ByteBuffer.wrap(bytes2);
        ByteBuffer BB3  = ByteBuffer.wrap(bytes3);

        Stations s1 = new BufferedStations(stringList1, BB1);
        Stations s2 = new BufferedStations(stringList2, BB2);
        Stations s3 = new BufferedStations(stringList3, BB3);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(1,s1.size()),
                ()-> Assertions.assertEquals(5,s2.size()),
                ()-> Assertions.assertEquals(6,s3.size())
        );
    }

    @Test
    void BufferedStationsTestException(){
        List<String> stringList = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Genève");

        byte[] bytes = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1" +
                " 00 06 04 ab cd ef 21 21 21 21" +
                " 00 02 ff ff ff ff ff ff ff ff" +
                " 00 02 7f ff ff ff 7f ff ff ff" +
                " 00 04 80 00 00 00 80 00 00 00");

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        Stations s1 = new BufferedStations(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.name(5)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.name(12)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.name(-1)),

                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.latitude(5)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.latitude(12)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.latitude(-1)),

                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.longitude(5)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.longitude(12)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> s1.longitude(-1))
        );
    }
}
