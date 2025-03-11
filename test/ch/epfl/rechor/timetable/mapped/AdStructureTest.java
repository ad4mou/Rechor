package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;


import static ch.epfl.rechor.timetable.mapped.BufferedStations.*;
import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static org.junit.jupiter.api.Assertions.*;

class AdStructureTest {
    private static final int NAME_ID = 0;
    private static final int STATION_ID = 1;
    private static final int LON = 1;
    private static final int LAT = 2;
    private static final int ALIAS_ID = 0;
    private static final int STATION_NAME_ID = 1;

    @Test
    void constructorWorksWithTrivialExample() {
        Structure structure = new Structure(
                field(0, U16),
                field(1, Structure.FieldType.U8),
                field(2, Structure.FieldType.S32));

        assertAll(
                () -> assertEquals(7, structure.totalSize()),
                () -> assertEquals(37, structure.offset(1, 5)));

    }

    //Example 2.3
    @Test
    void structureOfStationsWorks() {
        Structure structure = new Structure(
                field(NAME_ID, U16),
                field(LON, Structure.FieldType.S32),
                field(LAT, Structure.FieldType.S32));

        assertAll(
                () -> assertEquals(10, structure.totalSize()),
                () -> assertEquals(76, structure.offset(LAT, 7)),
                () -> assertEquals(0, structure.offset(NAME_ID, 0)),
                () -> assertEquals(122, structure.offset(LON, 12)));
    }

    //Example 2.4
    @Test
    void structureOfStationAliasesWorks() {
        Structure structure = new Structure(
                field(ALIAS_ID, U16),
                field(STATION_NAME_ID, U16));

        assertAll(
                () -> assertEquals(4, structure.totalSize()),
                () -> assertEquals(2, structure.offset(STATION_NAME_ID, 0)),
                () -> assertEquals(84, structure.offset(ALIAS_ID, 21))
        );
    }

    @Test
    void structureOfPlatformsWorks() {
        Structure structure = new Structure(
                field(NAME_ID, U16),
                field(STATION_ID, U16));

        assertAll(
                () -> assertEquals(4, structure.totalSize()),
                () -> assertEquals(4, structure.offset(NAME_ID, 1)),
                () -> assertEquals(98, structure.offset(STATION_ID, 24))
        );
    }

    @Test
    void structureWorksWithManyFields() {
        Structure structure = new Structure(
                field(0, Structure.FieldType.S32),
                field(1, U16),
                field(2, U16),
                field(3, Structure.FieldType.S32),
                field(4, Structure.FieldType.U8),
                field(5, Structure.FieldType.S32),
                field(6, Structure.FieldType.U8),
                field(7, U16),
                field(8, Structure.FieldType.U8),
                field(9, Structure.FieldType.U8),
                field(10, Structure.FieldType.S32));

        assertAll(
                () -> assertEquals(26, structure.totalSize()),
                () -> assertEquals(26, structure.offset(0, 1)),
                () -> assertEquals(38, structure.offset(4, 1)),
                () -> assertEquals(17, structure.offset(6, 0)));
    }


    @Test
    void structureConstructorThrows() {

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () ->{
                    Structure structure = new Structure(field(1, Structure.FieldType.U8));
                    }),

                () -> assertThrows(IllegalArgumentException.class, () -> {
            Structure structure = new Structure(
                    field(0, Structure.FieldType.S32),
                    field(1, U16),
                    field(2, U16),
                    field(3, Structure.FieldType.S32),
                    field(4, Structure.FieldType.U8),
                    field(6, Structure.FieldType.U8),
                    field(7, U16),
                    field(8, Structure.FieldType.U8),
                    field(9, Structure.FieldType.U8),
                    field(10, Structure.FieldType.S32));
        }),

        () -> assertThrows(IllegalArgumentException.class, () -> {
           Structure structure = new Structure(
                   field(0, Structure.FieldType.U8),
                   field(-8, Structure.FieldType.S32));}));

    }

    @Test
    void offsetThrows(){
        Structure structure = new Structure(
                field(NAME_ID, U16),
                field(LON, Structure.FieldType.S32),
                field(LAT, Structure.FieldType.S32));
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class, () ->{
                   structure.offset(3, 8);
                }),

                () -> assertThrows(IndexOutOfBoundsException.class, () -> {
                    structure.offset(-1, 10);
                }),

                () -> assertThrows(IndexOutOfBoundsException.class, () ->{
                    structure.offset(150, 0);
                })
        );
    }

    @Test
    void FieldThrows(){

        assertAll(
                () -> assertThrows(NullPointerException.class, () -> {
                    field(3, null);
                }),
                () -> assertThrows(NullPointerException.class, () -> {
                    field(-50, null);
                }),
                () -> assertThrows(NullPointerException.class, () -> {
                    new Structure.Field(1000, null);
                })

        );
    }
    
    //Example 3.1
    @Test
    void offsetWorksWithNontrivialExample(){
        int ALIAS_ID = 0;
        int STATION_NAME_ID = 1;

        Structure STRUCTURE = new Structure(
                field(ALIAS_ID, U16),
                field(STATION_NAME_ID, U16));

        assertEquals(6, STRUCTURE.offset(STATION_NAME_ID, 1));

    }


    




}

