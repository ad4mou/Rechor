package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.Random;

/**
 * A journey is a public and immutable record that represents a journey containing multiple legs.
 *
 * @author Louis Daffaud (392694)
 */
public class LouStructureTest {

    private static final int ITERATIONS = 10;

    @Test
    void StructureTestFieldTypeNull()
    {
        Assertions.assertThrows(NullPointerException.class, ()-> new Structure.Field(0, null));
    }

    @RepeatedTest(ITERATIONS)
    void StructureTestConstFieldMethodField() {
        Random rand = new Random();

        int index = rand.nextInt();


        Structure.Field f1 = Structure.field(index, Structure.FieldType.U8);

        Structure.Field f2 = new Structure.Field(index, Structure.FieldType.U8);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(f1.index(), f2.index()),
                ()-> Assertions.assertEquals(f1.type(), f2.type())
        );
    }

    @RepeatedTest(ITERATIONS)
    void StructureTestConstFieldMethodField2() {
        Random rand = new Random();

        int index = rand.nextInt();


        Structure.Field f1 = Structure.field(index, Structure.FieldType.U16);

        Structure.Field f2 = new Structure.Field(index, Structure.FieldType.U16);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(f1.index(), f2.index()),
                ()-> Assertions.assertEquals(f1.type(), f2.type())
        );
    }

    @RepeatedTest(ITERATIONS)
    void StructureTestConstFieldMethodField3() {
        Random rand = new Random();

        int index = rand.nextInt();


        Structure.Field f1 = Structure.field(index, Structure.FieldType.S32);

        Structure.Field f2 = new Structure.Field(index, Structure.FieldType.S32);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(f1.index(), f2.index()),
                ()-> Assertions.assertEquals(f1.type(), f2.type())
        );
    }
    @RepeatedTest(ITERATIONS)
    void StructureTrivialTestFieldType() {
        Random rand = new Random();

        int index = rand.nextInt();


        Structure.Field f1 = Structure.field(index, Structure.FieldType.S32);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(f1.index(), index),
                ()-> Assertions.assertEquals(f1.type(), Structure.FieldType.S32)
        );
    }

    @Test
    void StructureTestConstructorException() {
        Structure.Field f0 = Structure.field(0, Structure.FieldType.S32);
        Structure.Field f0bis = Structure.field(0, Structure.FieldType.S32);
        Structure.Field f1 = Structure.field(1, Structure.FieldType.S32);
        Structure.Field f2 = Structure.field(2, Structure.FieldType.S32);
        Structure.Field f3 = Structure.field(3, Structure.FieldType.S32);
        Structure.Field f4 = Structure.field(4, Structure.FieldType.S32);
        Structure.Field f5 = Structure.field(5, Structure.FieldType.S32);

        Assertions.assertAll(
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()-> new Structure(f1)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()-> new Structure(f1, f2, f3)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()-> new Structure(f0,f2)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()-> new Structure(f0,f0bis)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()-> new Structure(f0,f0)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()-> new Structure(f0, f1, f2, f3, f5)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()-> new Structure(f0, f1, f2, f2))
        );
    }

    @Test
    void StructureTestConstructorException2() {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.S32);
        Structure.Field f0bis = new Structure.Field(0, Structure.FieldType.S32);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.S32);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.S32);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.S32);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.S32);

        Assertions.assertAll(
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()->new Structure(f1)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()->new Structure(f1, f2, f3)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()->new Structure(f0,f2)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()->new Structure(f0,f0bis)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()->new Structure(f0,f0)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()->new Structure(f0, f1, f2, f3, f5)),
                ()-> Assertions.assertThrows(IllegalArgumentException.class, ()->new Structure(f0, f1, f2, f2))
        );
    }

    @Test
    void StructureTestTotalSize1() {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.S32);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.S32);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.S32);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.S32);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.S32);

        Structure structure = new Structure(f0, f1, f2, f3, f4, f5);

        Assertions.assertEquals(4 * 6, structure.totalSize());
    }

    @Test
    void StructureTestTotalSize2() {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U16);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U16);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U16);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.U16);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.U16);

        Structure structure = new Structure(f0, f1, f2, f3, f4, f5);

        Assertions.assertEquals(2 * 6, structure.totalSize());
    }

    @Test
    void StructureTestTotalSize3() {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U8);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U8);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.U8);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.U8);

        Structure structure = new Structure(f0, f1, f2, f3, f4, f5);

        Assertions.assertEquals(6, structure.totalSize());
    }

    @Test
    void StructureTestTotalSize4() {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U16);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.S32);

        Structure structure = new Structure(f0, f1, f2, f3, f4, f5);

        Assertions.assertEquals(2 * 1 + 2 * 2 + 2 * 4, structure.totalSize());
    }

    @Test
    void StructureTestOffSet() {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U16);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);
        Structure.Field f5 = new Structure.Field(5, Structure.FieldType.S32);
        Structure.Field f6 = new Structure.Field(6, Structure.FieldType.U8);
        Structure.Field f7 = new Structure.Field(7, Structure.FieldType.U16);

        Structure structure = new Structure(f0, f1, f2, f3, f4, f5, f6, f7);

        Assertions.assertAll(
                () -> Assertions.assertEquals(1 * 17 + 3 * 1 + 2 * 2 + 2 * 4, structure.offset(7,1)),
                () -> Assertions.assertEquals(0 * 17 + 2 * 1 + 2 * 2 + 2 * 4, structure.offset(6,0)),
                () -> Assertions.assertEquals(3 * 17 + 2 * 1 + 2 * 2, structure.offset(4,3)),
                () -> Assertions.assertEquals(2 * 17 + 2 * 1 + 2 * 2, structure.offset(4,2)),
                () -> Assertions.assertEquals(1, structure.offset(1,0)),
                () -> Assertions.assertEquals(0, structure.offset(0,0))
        );
    }

    @Test
    void StructureTestOffSetException() {
        Structure.Field f0 = new Structure.Field(0, Structure.FieldType.U8);
        Structure.Field f1 = new Structure.Field(1, Structure.FieldType.U16);
        Structure.Field f2 = new Structure.Field(2, Structure.FieldType.U16);
        Structure.Field f3 = new Structure.Field(3, Structure.FieldType.U8);
        Structure.Field f4 = new Structure.Field(4, Structure.FieldType.S32);

        Structure structure = new Structure(f0, f1, f2, f3, f4);

        Assertions.assertAll(
                () -> Assertions.assertThrows(IndexOutOfBoundsException.class,() -> structure.offset(5,0)),
                () -> Assertions.assertThrows(IndexOutOfBoundsException.class,() -> structure.offset(12345,0)),
                () -> Assertions.assertThrows(IndexOutOfBoundsException.class,() -> structure.offset(-1,0))
        );
    }
}
