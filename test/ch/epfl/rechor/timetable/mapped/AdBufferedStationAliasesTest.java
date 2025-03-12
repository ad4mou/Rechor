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
    void aliasAndStationNameWorksWithTrivialExample(){

        assertAll(
                () -> assertEquals("Losanna", a.alias(0)),
                () -> assertEquals("Lausanne", a.stationName(0)),
                () -> assertEquals("Anet", a.alias(1)),
                () -> assertEquals("Ins", a.stationName(1)));

    }

    public List<String> z = List.of("A","B","C","D","Paris","Marseille","Lille","Lyon","New York","Paname","NY","Parigi");
    byte[] bytes2 = hexFormat.parseHex("00 09 00 04 00 0A 00 08 00 0B 00 04");
    BufferedStationAliases y = new BufferedStationAliases(z, ByteBuffer.wrap(bytes2));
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


    //With a Bigger example :

    List<String> Table = List.of("1","70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux",
            "A","B","C","D","Paris","Marseille","Lille","Lyon","New York","Paname","Parigi", "Genève", "Geneva",
            "Londres", "London", "Nueva York", "Venise", "Venezia", "Bruxelles", "Brussel", "Rome", "Roma");


    BufferedStationAliases sa = new BufferedStationAliases(Table,
                            ByteBuffer.wrap(hexFormat.parseHex(
                                    "00 03 00 02 00 05 00 04 00 10 00 0b 00 13 00 12 00 15 00 14 00 16 00 0f " +
                                            "00 18 00 17 00 1a 00 19 00 1c 00 1b")));


    @Test
    void aliasWorksWithBigExample() {

        assertAll(
                () -> assertEquals("Ins", sa.alias(0)),
                () -> assertEquals("Losanna", sa.alias(1)),
                () -> assertEquals("Paname", sa.alias(2)),
                () -> assertEquals("Geneva", sa.alias(3)),
                () -> assertEquals("London", sa.alias(4)),
                () -> assertEquals("Nueva York", sa.alias(5)),
                () -> assertEquals("Venezia", sa.alias(6)),
                () -> assertEquals("Brussel", sa.alias(7)),
                () -> assertEquals("Roma", sa.alias(8)));
    }

    @Test
    void stationNameWorksWithBigExample(){
        assertAll(
                () -> assertEquals("Anet", sa.stationName(0)),
                () -> assertEquals("Lausanne", sa.stationName(1)),
                () -> assertEquals("Paris", sa.stationName(2)),
                () -> assertEquals("Genève", sa.stationName(3)),
                () -> assertEquals("Londres", sa.stationName(4)),
                () -> assertEquals("New York", sa.stationName(5)),
                () -> assertEquals("Venise", sa.stationName(6)),
                () -> assertEquals("Bruxelles", sa.stationName(7)),
                () -> assertEquals("Rome", sa.stationName(8))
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
                    sa.alias(-1);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.alias(1500);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.alias(9);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.alias(10);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.alias(100);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationName(-12);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationName(504);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationName(11);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationName(108);
                }),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    sa.stationName(100);
                })
        );
    }




}