package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AdBufferedStationAliasesTest {

    public List<String> stringTable = List.of("1","70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");

    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03");
    BufferedStationAliases a = new BufferedStationAliases(stringTable, ByteBuffer.wrap(bytes));

    public List z = List.of("A","B","C","D","Paris","Marseille","Lille","Lyon","New York","Paname","NY","Parigi");
    HexFormat hexFormats = HexFormat.ofDelimiter(" ");
    byte[] bytes2 = hexFormat.parseHex("00 09 00 04 00 0A 00 08 00 0B 00 04");
    BufferedStationAliases y = new BufferedStationAliases(z, ByteBuffer.wrap(bytes2));


    //Example 2.6.2
    @Test
    void aliasAndStationNameWorksWithTrivialExample(){

        assertAll(
                () -> assertEquals("Losanna", a.alias(0)),
                () -> assertEquals("Lausanne", a.stationName(0)),
                () -> assertEquals("Anet", a.alias(1)),
                () -> assertEquals("Ins", a.stationName(1)));

    }

    @Test
    void aliasAndStationNameWorksWithTrivialExample2(){

        assertAll(
                () -> assertEquals("Paname", y.alias(0)),
                () -> assertEquals("Paris", y.stationName(0)),
                () -> assertEquals("New York", y.stationName(1)),
                () -> assertEquals("Parigi", y.alias(2)));

    }

    @Test
    void sizeWorksWithTrivialExample(){
        assertEquals(2, a.size());
    }










}