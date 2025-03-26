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
                () -> assertEquals("Aach (Hegau), Aachquelle", t.stations().name(0))
        );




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