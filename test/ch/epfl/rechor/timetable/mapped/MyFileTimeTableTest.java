package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyFileTimeTableTest {
    private TimeTable t;

    @BeforeEach
    void setUp() throws IOException {
        assertDoesNotThrow(() -> {
            t = FileTimeTable.in(Path.of("timetable"));
        });
    }


    @Test
    void stationsWorks(){

        assertAll(
                () -> assertEquals( "Gruyères"    ,  t.stations().name(11486)),
                () -> assertEquals("Ecublens VD, EPFL", t.stations().name(7872)),
                () -> assertEquals("Aach (Hegau), Aachquelle", t.stations().name(0)),
                () -> assertEquals("Aarburg, Alter Friedhof", t.stations().name(77)),
                () -> assertEquals("Aarau, Allmendweg", t.stations().name(16)),
                () -> assertEquals("Achseten, Bönigen", t.stations().name(128)),
                () -> assertEquals("Aigle, La Chapelle", t.stations().name(128*3)),
                () -> assertEquals("Bardonnex, Feuillat", t.stations().name(128*18)),
                () -> assertEquals("Pezzolo, Paese", t.stations().name(128*167))


        );




    }

    @Test
    void routesWorks(){

        assertAll(
                () -> assertEquals( "001A"    ,  t.routes().name(0)),
                () -> assertEquals("001B", t.routes().name(1)),
                () -> assertEquals("611B", t.routes().name(48)),
                () -> assertEquals("B 3907", t.routes().name(48*9)),
                () -> assertEquals("S 30325", t.routes().name(48*90))

        );




    }

    @Test
    void transfersWorks(){

        assertEquals(5,t.transfers().minutesBetween(0,0));




    }

    @Test
    void connectionWorks(){
        Connections connections = t.connectionsFor(java.time.LocalDate.of(2025, 3, 23));
        assertEquals(22150,connections.depStopId(0));




    }



    @Test
    void testInValidDirectory() throws IOException {
        assertNotNull(t);
    }

    @Test
    void testInInvalidDirectory() {
        assertThrows(IOException.class, () -> FileTimeTable.in(Path.of("tfydh")));
    }

    @Test
    void testGetStations() {
        assertNotNull(t.stations());
    }

    @Test
    void testGetRoutes() {
        assertNotNull(t.routes());
    }

    @Test
    void testGetTransfers() {
        assertNotNull(t.transfers());
    }

    @Test
    void testStringTableNotEmpty() throws IOException {
        FileTimeTable ft = (FileTimeTable) FileTimeTable.in(Path.of("timetable"));
        List<String> stringTable = ft.stringTable();
        assertNotNull(stringTable);
        assertFalse(stringTable.isEmpty());
    }

    @Test
    void testTripsForValidDate() {
        Trips trips = t.tripsFor(java.time.LocalDate.of(2025, 3, 18));
        assertNotNull(trips);
    }

    @Test
    void testTripsForValidDate2() {
        Trips trips = t.tripsFor(java.time.LocalDate.of(2025, 3, 21));
        assertNotNull(trips);
    }
    @Test
    void testTripsForInvalidDate() {
        assertThrows(UncheckedIOException.class, ()-> {t.tripsFor(java.time.LocalDate.of(2025, 3, 24));});
    }

    @Test
    void testConnectionsForValidDate() {
        Connections connections = t.connectionsFor(java.time.LocalDate.of(2025, 3, 17));
        assertNotNull(connections);
        assertTrue(connections.size() > 0);
    }

    @Test
    void testConnectionsForValidDate2() {
        Connections connections = t.connectionsFor(java.time.LocalDate.of(2025, 3, 21));
        assertNotNull(connections);
        assertTrue(connections.size() > 0);
    }

    @Test
    void testConnectionsForINValidDate() {
        assertThrows(UncheckedIOException.class, ()-> {t.connectionsFor(java.time.LocalDate.of(2024, 3, 21));});
    }


    @Test
    void inWorksProperly() throws IOException {
        t = FileTimeTable.in(Path.of("timetable"));
        assertAll(
                () -> assertEquals("Ecublens VD, EPFL",t.stations().name(7872)),
                () -> assertEquals("Gruyères", t.stations().name(11486))
        );



    }

}