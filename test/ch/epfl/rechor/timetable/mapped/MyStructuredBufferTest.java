package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class MyStructuredBufferTest {

    @Test
    void sizeU16() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.U16));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertEquals(4, c.size());
    }

    @Test
    void sizeS32() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00 90");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertEquals(4, c.size());
    }

    @Test
    void sizeU8() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00 90");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertEquals(16, c.size());
    }

    @Test
    void ConstructeurException() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        assertThrows(IllegalArgumentException.class, () -> {
            new StructuredBuffer(a, b);
        });

    }

    @Test
    void getU8() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertEquals(00, c.getU8(1, 0));
    }

    @Test
    void getU16() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertEquals(0x0001, c.getU16(0, 3));
    }

    @Test
    void getS32() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertEquals(0x00050004, c.getS32(0, 0));
    }


    @Test
    void getU8Illleagal1() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getU8(1, 20);
        });
    }

    @Test
    void getU16Illegal1() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getU8(0, 20);
        });
    }

    @Test
    void getS32Illegal1() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getS32(0, 20);
        });
    }

    @Test
    void getU8Illleagal2() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getU8(1, -1);
        });
    }

    @Test
    void getU16Illegal2() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getU16(0, -1);
        });
    }

    @Test
    void getS32Illegal2() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getS32(0, -1);
        });
    }

    @Test
    void getU8Illleagal3() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getU8(-1, 1);
        });
    }

    @Test
    void getU16Illegal3() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getU16(-1, 1);
        });
    }

    @Test
    void getS32Illegal3() {
        Structure a = new Structure(Structure.field(0, Structure.FieldType.S32),
                Structure.field(1, Structure.FieldType.U8));
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03 00 00 01 23 AF 57 00");
        ByteBuffer b = ByteBuffer.wrap(bytes);
        StructuredBuffer c = new StructuredBuffer(a, b);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            c.getS32(-1, 2);
        });
    }
}