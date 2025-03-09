package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static org.junit.jupiter.api.Assertions.*;

class AdStructuredBufferTest {


    Structure s = new Structure(
            field(0, U16),
            field(1, Structure.FieldType.S32),
            field(2, Structure.FieldType.U8),
            field(3, U16));

    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    ByteBuffer b = ByteBuffer.wrap(hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f" + " a1 00 06 04 dc cc 12 21 18" +
            " da 03 fa b2 4c 10 00 02 00"+ " 03 00 00 00 00 00 01 00 00" + " 00 00 00 01 f7 20 38 ff 2b"));
    StructuredBuffer a = new StructuredBuffer(s, b);

    @Test
    void sizeWorksWithBigBuffer(){
        assertEquals(5, a.size());
    }

    @Test
    void getWorksForBigBuffer(){
        assertAll(
                () -> assertEquals(100981964, a.getS32(1, 1)),
                () -> assertEquals(768, a.getU16(0, 3)),
                () -> assertEquals(0, a.getU8(2, 2)),
                () -> assertEquals(5151, a.getU16(3, 0)),
                () -> assertEquals(0, a.getS32(1, 3)),
                () -> assertEquals(65323, a.getU16(3, 4)),
                () -> assertEquals(-88978416, a.getS32(1, 2)),
                () -> assertEquals(4, a.getU16(0, 0)),
                () -> assertEquals(79088148, a.getS32(1, 0)),
                () -> assertEquals(18, a.getU8(2, 1)),
                () -> assertEquals(512, a.getU16(3, 2)),
                () -> assertEquals(128800, a.getS32(1, 4)),
                () -> assertEquals(56, a.getU8(2, 4)),
                () -> assertEquals(8472, a.getU16(3, 1)));
    }




}