package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.StationAliases;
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
public class LouBufferedStationsAliasesTest {

    @Test
    void BufferedStationsAliasesTestOnGivenExample(){
        List<String> stringList = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Palézieux");

        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03");

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        StationAliases s1 = new BufferedStationAliases(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertEquals("Lausanne",s1.stationName(0)),
                ()-> Assertions.assertEquals("Ins",s1.stationName(1)),
                ()-> Assertions.assertEquals("Losanna",s1.alias(0)),
                ()-> Assertions.assertEquals("Anet",s1.alias(1))
        );
    }

    @Test
    void BufferedStationsAliasesTestOnNonTrivialInputs(){
        List<String> stringList = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Pal", "Ren", "Palézieux", "Renens", "Crissier", "Genève" ,"Geneva");

        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 02 00 03" +//Ins
                " 00 0c 00 0b" +//Genève
                " 00 06 00 08" +//Palézieux
                " 00 07 00 09" + //Renens
                " 00 05 00 04");//Lausanne

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        StationAliases sA = new BufferedStationAliases(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertEquals("Ins", sA.stationName(0)),
                ()-> Assertions.assertEquals("Anet", sA.alias(0)),

                ()-> Assertions.assertEquals("Genève", sA.stationName(1)),
                ()-> Assertions.assertEquals("Geneva", sA.alias(1)),

                ()-> Assertions.assertEquals("Palézieux", sA.stationName(2)),
                ()-> Assertions.assertEquals("Pal", sA.alias(2)),

                ()-> Assertions.assertEquals("Renens", sA.stationName(3)),
                ()-> Assertions.assertEquals("Ren", sA.alias(3)),

                ()-> Assertions.assertEquals("Lausanne", sA.stationName(4)),
                ()-> Assertions.assertEquals("Losanna", sA.alias(4))
        );
    }

    @Test
    void BufferedStationsAliasesTestException(){
        List<String> stringList = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Pal", "Ren", "Palézieux", "Renens", "Crissier", "Genève" ,"Geneva");

        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 02 00 03" +//Ins
                " 00 0c 00 0b" +//Genève
                " 00 06 00 08" +//Palézieux
                " 00 07 00 09" + //Renens
                " 00 05 00 04");//Lausanne

        ByteBuffer BB= ByteBuffer.wrap(bytes);
        StationAliases sA = new BufferedStationAliases(stringList, BB);

        Assertions.assertAll(
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sA.stationName(5)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sA.stationName(12)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sA.stationName(-1)),

                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sA.alias(5)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sA.alias(12)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sA.alias(-1))
        );
    }
}
