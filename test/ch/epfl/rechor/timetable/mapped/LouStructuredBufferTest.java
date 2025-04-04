package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Random;

/**
 * A journey is a public and immutable record that represents a journey containing multiple legs.
 *
 * @author Louis Daffaud (392694)
 */
public class LouStructuredBufferTest {

    private final HexFormat hexFormat = HexFormat.ofDelimiter(" ");


    private static final int ITERATIONS = 10;

    @RepeatedTest(ITERATIONS)
    void StructuredBufferTestException()
    {
        Random rand = new Random();

        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U16);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.S32);

        Structure structure = new Structure(f0, f1, f2, f3, f4, f5);

        int nb;

        do{
            nb = rand.nextInt();
        }while (nb % 14 == 0 || nb < 0);

        ByteBuffer bB = ByteBuffer.allocate(nb) ;

        Assertions.assertThrows(IllegalArgumentException.class, ()-> new StructuredBuffer(structure,bB));
    }


    @Test
    void StructuredBufferTestSize()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.S32);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);

        Structure structure1 = new Structure(f0, f1, f2, f3);
        Structure structure2 = new Structure(f0, f1);
        Structure structure3 = new Structure(f0, f1, f2);


        ByteBuffer bB0 = ByteBuffer.allocate(8);
        ByteBuffer bB1 = ByteBuffer.allocate(9);
        ByteBuffer bB2 = ByteBuffer.allocate(54);
        ByteBuffer bB3 = ByteBuffer.allocate(14);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(8 / 8, new StructuredBuffer(structure1, bB0).size()),
                ()-> Assertions.assertEquals(9 / 3, new StructuredBuffer(structure2, bB1).size()),
                ()-> Assertions.assertEquals(54 / 3, new StructuredBuffer(structure2, bB2).size()),
                ()-> Assertions.assertEquals(14 / 7, new StructuredBuffer(structure3, bB3).size())
        );
    }

    @RepeatedTest(ITERATIONS)
    void StructuredBufferTestSize2()
    {
        Random rand = new Random();

        int nb = rand.nextInt(0,100);

        int nbByteField = 0;

        ArrayList<Structure.Field> fields = new ArrayList<Structure.Field>();


        for (int i = 0; i < nb; i++) {
            int x = rand.nextInt(1,4);
            if(x==1) {
                fields.add(new Structure.Field(i, Structure.FieldType.U8));
                nbByteField += 1;
            }
            if(x==2) {
                fields.add(new Structure.Field(i, Structure.FieldType.U16));
                nbByteField += 2;
            }

            if(x==3) {
                fields.add(new Structure.Field(i, Structure.FieldType.S32));
                nbByteField += 4;
            }
        }

        final int totalExpectedSize = nbByteField;
        int nb2 = rand.nextInt(1,50);
        final int expectedSize = nb2;

        byte[] bytes = new byte[totalExpectedSize *nb2];
        ByteBuffer BB1 = ByteBuffer.wrap(bytes);
        Structure s1 = new Structure(fields.toArray(new Structure.Field[0]));
        StructuredBuffer SB1 = new StructuredBuffer(s1, BB1);

        Assertions.assertAll(
                ()->Assertions.assertEquals(totalExpectedSize, s1.totalSize()),
                ()-> Assertions.assertEquals(expectedSize, SB1.size()));

    }

    @Test
    void StructuredBufferTestSize3()
    {
        List<String> stringList = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Palézieux", "Renens", "Crissier", "Genève" ,"Geneva");


        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.S32);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);

        Structure structure1 = new Structure(f0, f1, f2, f3);

        byte[] bytes1 = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1" +
                " 00 09 04 ab cd ef 21 21 21 21" +//long = 78368239, lat = 555819297
                " 00 02 12 34 56 78 98 76 54 32" +//long = 305419896, lat = -1737075662
                " 00 06 aa bb cc dd ee dd cc bb" +//long = -1430532899, lat =-287454021
                " 00 08 11 11 11 11 22 22 22 22" +//long = 286331153, lat = 572662306
                " 00 07 33 33 33 33 44 44 44 44" +//long = 858993459, lat = 1145324612
                " 34 42 42 42");
        byte[] bytes2 = hexFormat.parseHex("");

        ByteBuffer BB1 = ByteBuffer.wrap(bytes1);
        ByteBuffer BB2 = ByteBuffer.wrap(bytes2);


        StructuredBuffer SB1 = new StructuredBuffer(structure1, BB1);
        StructuredBuffer SB2 = new StructuredBuffer(structure1, BB2);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(8, SB1.size()),
                ()-> Assertions.assertEquals(0, SB2.size())
        );
    }

    @Test
    void StructuredBufferGetU8Exception()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U16);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.S32);
        Structure.Field f6 = new Structure.Field(6, Structure.FieldType.U8);
        Structure.Field f7 = new Structure.Field(7, Structure.FieldType.U16);


        Structure s1 = new Structure(f0, f1, f2, f3, f4 ,f5, f6, f7);
        Structure s2 = new Structure(f0, f1, f2, f3, f4);
        Structure s3 = new Structure(f0);
        Structure s4 = new Structure(f0, f1, f2);

        ByteBuffer bB1 = ByteBuffer.allocate(17);
        ByteBuffer bB2 = ByteBuffer.allocate(10);

        StructuredBuffer sB1 = new StructuredBuffer(s1, bB1);
        StructuredBuffer sB2 = new StructuredBuffer(s2, bB2);
        StructuredBuffer sB3 = new StructuredBuffer(s3, bB2);
        StructuredBuffer sB4 = new StructuredBuffer(s4, bB2);


        Assertions.assertAll(
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU8(8,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU8(7,2)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU8(6,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU8(5,-1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU8(5,12)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB2.getU8(5,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU8(8,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU8(7,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU8(-1,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB3.getU8(-1,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB3.getU8(0,-1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB3.getU8(1,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB3.getU8(0,10)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(-1,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(3,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(2,2)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(Integer.MIN_VALUE,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(Integer.MAX_VALUE,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(0,Integer.MIN_VALUE)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(0,Integer.MAX_VALUE))

        );
    }

    @Test
    void StructuredBufferGetU16Exception()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U16);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.S32);
        Structure.Field f6 = new Structure.Field(6, Structure.FieldType.U8);
        Structure.Field f7 = new Structure.Field(7, Structure.FieldType.U16);


        Structure s1 = new Structure(f0, f1, f2, f3, f4 ,f5, f6, f7);
        Structure s2 = new Structure(f0, f1, f2, f3, f4);
        Structure s3 = new Structure(f0);
        Structure s4 = new Structure(f0, f1, f2);

        ByteBuffer bB1 = ByteBuffer.allocate(17);
        ByteBuffer bB2 = ByteBuffer.allocate(10);

        StructuredBuffer sB1 = new StructuredBuffer(s1, bB1);
        StructuredBuffer sB2 = new StructuredBuffer(s2, bB2);
        StructuredBuffer sB3 = new StructuredBuffer(s3, bB2);
        StructuredBuffer sB4 = new StructuredBuffer(s4, bB2);


        Assertions.assertAll(
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU16(8,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU16(7,2)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU16(6,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU16(5,4)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU16(-5,4)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU16(5,-1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getU16(5,12)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB2.getU16(5,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB2.getU16(7,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB3.getU16(0,10)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU16(5,3)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU16(0,5)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(Integer.MIN_VALUE,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(Integer.MAX_VALUE,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(0,Integer.MIN_VALUE)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(0,Integer.MAX_VALUE))
//                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB3.getU16(0,9)) we can get a U16 even if the 2 bytes aren't in the same element (and not in the same field) :/
        );
    }

    @Test
    void StructuredBufferGetS32Exception()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U16);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.S32);
        Structure.Field f6 = new Structure.Field(6, Structure.FieldType.U8);
        Structure.Field f7 = new Structure.Field(7, Structure.FieldType.U16);


        Structure s1 = new Structure(f0, f1, f2, f3, f4 ,f5, f6, f7);
        Structure s2 = new Structure(f0, f1, f2, f3, f4);
        Structure s3 = new Structure(f0);
        Structure s4 = new Structure(f0, f1, f2);

        ByteBuffer bB1 = ByteBuffer.allocate(17);
        ByteBuffer bB2 = ByteBuffer.allocate(10);


        StructuredBuffer sB1 = new StructuredBuffer(s1, bB1);
        StructuredBuffer sB2 = new StructuredBuffer(s2, bB2);
        StructuredBuffer sB3 = new StructuredBuffer(s3, bB2);
        StructuredBuffer sB4 = new StructuredBuffer(s4, bB2);


        Assertions.assertAll(
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getS32(8,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getS32(7,2)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getS32(6,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getS32(5,-1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getS32(5,12)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB2.getS32(5,1)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getS32(6,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getS32(7,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB1.getS32(-1,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB3.getU16(0,10)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU16(5,3)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU16(0,5)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(Integer.MIN_VALUE,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(Integer.MAX_VALUE,0)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(0,Integer.MIN_VALUE)),
                ()->Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> sB4.getU8(0,Integer.MAX_VALUE))
        );
    }

    @Test
    void StructuredBufferGetU8()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.S32);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);

        Structure structure1 = new Structure(f0, f1, f2, f3);

        byte[] bytes1 = hexFormat.parseHex("00 04 04 b6 ca 14 21 14" +
                " 00 09 04 ab cd ef 21 21" +
                " 00 02 12 34 56 78 98 76" +
                " 00 06 aa bb cc dd ee dd" +
                " 00 08 11 11 11 11 22 22" +
                " 00 07 33 33 33 33 44 44" +
                " 34 42 42 42 54 65 76 89");

        ByteBuffer BB1 = ByteBuffer.wrap(bytes1);

        StructuredBuffer SB1 = new StructuredBuffer(structure1, BB1);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(0x0, SB1.getU8(0,0)),
                ()-> Assertions.assertEquals(0x04, SB1.getU8(1,0)),
                ()-> Assertions.assertEquals(0xb6, SB1.getU8(2,0)),
                ()-> Assertions.assertEquals(0x14, SB1.getU8(3,0)),
                ()-> Assertions.assertEquals(0x00, SB1.getU8(0,1)),
                ()-> Assertions.assertEquals(0xab, SB1.getU8(2,1)),
                ()-> Assertions.assertEquals(0x02, SB1.getU8(1,2)),
                ()-> Assertions.assertEquals(0x76, SB1.getU8(3,2)),
                ()-> Assertions.assertEquals(0x34, SB1.getU8(0,6)),
                ()-> Assertions.assertEquals(0x89, SB1.getU8(3,6))
        );
    }

    @Test
    void StructuredBufferGetU16()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.S32);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);

        Structure structure1 = new Structure(f0, f1, f2, f3);
        Structure structure2 = new Structure(f0, f1);

        byte[] bytes1 = hexFormat.parseHex("00 04 04 b6 ca 14 21 14" +
                " 00 09 04 ab cd ef 21 21" +
                " 00 02 12 34 56 78 98 76" +
                " 00 06 aa bb cc dd ee dd" +
                " 00 08 11 11 11 11 22 22" +
                " 00 07 33 33 33 33 44 44" +
                " 34 42 42 42 54 65 76 89");
        byte[] bytes2 = hexFormat.parseHex("12 34 45" +
                " 56 78 90");

        ByteBuffer BB1 = ByteBuffer.wrap(bytes1);
        ByteBuffer BB2 = ByteBuffer.wrap(bytes2);

        StructuredBuffer SB1 = new StructuredBuffer(structure1, BB1);
        StructuredBuffer SB2 = new StructuredBuffer(structure2, BB2);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(0x00_04, SB1.getU16(0,0)),
                ()-> Assertions.assertEquals(0x04_04, SB1.getU16(1,0)),
                ()-> Assertions.assertEquals(0xb6_ca, SB1.getU16(2,0)),
                ()-> Assertions.assertEquals(0x14_00, SB1.getU16(3,0)),

                ()-> Assertions.assertEquals(0x00_09, SB1.getU16(0,1)),
                ()-> Assertions.assertEquals(0xab_cd, SB1.getU16(2,1)),

                ()-> Assertions.assertEquals(0x02_12, SB1.getU16(1,2)),
                ()-> Assertions.assertEquals(0x76_00, SB1.getU16(3,2)),

                ()-> Assertions.assertEquals(0x34_42, SB1.getU16(0,6)),
                ()-> Assertions.assertEquals(0x42_54, SB1.getU16(2,6)),

                ()-> Assertions.assertEquals(0x78_90, SB2.getU16(1,1))
        );
    }

    @Test
    void StructuredBufferGetU16_2()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U8);

        Structure structure1 = new Structure(f0, f1);
        Structure structure2 = new Structure(f0);

        byte[] bytes1 = hexFormat.parseHex("12 34");
        byte[] bytes2 = hexFormat.parseHex("12 34 45 " +
                "56 78 90");

        ByteBuffer BB1 = ByteBuffer.wrap(bytes1);
        ByteBuffer BB2 = ByteBuffer.wrap(bytes2);

        StructuredBuffer SB1 = new StructuredBuffer(structure1, BB1);
        StructuredBuffer SB2 = new StructuredBuffer(structure2, BB2);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(0x12_34, SB1.getU16(0,0)),

                ()-> Assertions.assertEquals(0x12_34, SB2.getU16(0,0)),
                ()-> Assertions.assertEquals(0x34_45, SB2.getU16(0,1)),
                ()-> Assertions.assertEquals(0x45_56, SB2.getU16(0,2)),
                ()-> Assertions.assertEquals(0x78_90, SB2.getU16(0,4))

        );
    }

    @Test
    void StructuredBufferGetS32()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.S32);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);

        Structure structure1 = new Structure(f0, f1, f2, f3);
        Structure structure2 = new Structure(f0, f1, f2);

        byte[] bytes1 = hexFormat.parseHex("00 04 04 b6 ca 14 21 14" +
                " 00 09 04 ab cd ef 21 21" +
                " 00 02 12 34 56 78 98 76" +
                " 00 06 aa bb cc dd ee dd" +
                " 00 08 11 11 11 11 22 22" +
                " 00 07 33 33 33 33 44 44" +
                " 34 42 42 42 54 65 76 89");
        byte[] bytes2 = hexFormat.parseHex("12 34 45 12 34 45 78" +
                " 56 78 90 98 76 54 32");

        ByteBuffer BB1 = ByteBuffer.wrap(bytes1);
        ByteBuffer BB2 = ByteBuffer.wrap(bytes2);

        StructuredBuffer SB1 = new StructuredBuffer(structure1, BB1);
        StructuredBuffer SB2 = new StructuredBuffer(structure2, BB2);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(0x00_04_04_b6, SB1.getS32(0,0)),
                ()-> Assertions.assertEquals(0x04_04_b6_ca, SB1.getS32(1,0)),
                ()-> Assertions.assertEquals(0xb6_ca_14_21, SB1.getS32(2,0)),
                ()-> Assertions.assertEquals(0x14_00_09_04, SB1.getS32(3,0)),

                ()-> Assertions.assertEquals(0x00_09_04_ab, SB1.getS32(0,1)),
                ()-> Assertions.assertEquals(0xab_cd_ef_21, SB1.getS32(2,1)),

                ()-> Assertions.assertEquals(0x02_12_34_56, SB1.getS32(1,2)),
                ()-> Assertions.assertEquals(0x76_00_06_aa, SB1.getS32(3,2)),

                ()-> Assertions.assertEquals(0x34_42_42_42, SB1.getS32(0,6)),
                ()-> Assertions.assertEquals(0x42_54_65_76, SB1.getS32(2,6)),

                ()-> Assertions.assertEquals(0x98_76_54_32, SB2.getS32(2,1))
        );
    }

    @Test
    void StructuredBufferGetS32_2()
    {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U8);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U8);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);

        Structure.Field ff0 = new Structure.Field(0, Structure.FieldType.U16);
        Structure.Field ff1= new Structure.Field(1, Structure.FieldType.U16);

        Structure.Field fff1= new Structure.Field(2, Structure.FieldType.U16);

        Structure.Field fff0= new Structure.Field(0, Structure.FieldType.S32);

        Structure structure1 = new Structure(f0, f1, f2, f3);
        Structure structure2 = new Structure(f0);
        Structure structure3 = new Structure(ff0, ff1);
        Structure structure4 = new Structure(ff0, f1, f2);
        Structure structure5 = new Structure(f0, f1, fff1);
        Structure structure6 = new Structure(fff0);




        byte[] bytes1 = hexFormat.parseHex("12 34 56 78");

        ByteBuffer BB1 = ByteBuffer.wrap(bytes1);

        StructuredBuffer SB1 = new StructuredBuffer(structure1, BB1);
        StructuredBuffer SB2 = new StructuredBuffer(structure2, BB1);
        StructuredBuffer SB3 = new StructuredBuffer(structure3, BB1);
        StructuredBuffer SB4 = new StructuredBuffer(structure4, BB1);
        StructuredBuffer SB5 = new StructuredBuffer(structure5, BB1);
        StructuredBuffer SB6 = new StructuredBuffer(structure6, BB1);



        Assertions.assertAll(
                ()-> Assertions.assertEquals(0x12_34_56_78, SB1.getS32(0,0)),
                ()-> Assertions.assertEquals(0x12_34_56_78, SB2.getS32(0,0)),
                ()-> Assertions.assertEquals(0x12_34_56_78, SB3.getS32(0,0)),
                ()-> Assertions.assertEquals(0x12_34_56_78, SB4.getS32(0,0)),
                ()-> Assertions.assertEquals(0x12_34_56_78, SB5.getS32(0,0)),
                ()-> Assertions.assertEquals(0x12_34_56_78, SB6.getS32(0,0))
        );
    }
}
