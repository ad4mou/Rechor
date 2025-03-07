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


    //Example 2.6.2
    @Test
    void aliasWorksWithTrivialExample(){
        assertAll(
                //() -> assertEquals()


        );
    }






}