package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileTimeTableTest {

    private FileTimeTable t;

    @BeforeEach
    void setUp() throws IOException {
        t = (FileTimeTable) FileTimeTable.in(Path.of("timetable"));
        System.out.println("FileTimeTable chargé avec succès !");

    }


    @Test
    void testInValidDirectory() throws IOException {
        assertNotNull(t, "L'instance de FileTimeTable ne devrait pas être nulle");
    }

    @Test
    void testInInvalidDirectory() {
        assertThrows(IOException.class, () -> FileTimeTable.in(Path.of("tfydh")),
                "Devrait lever IOException si le répertoire est invalide");
    }

    @Test
    void testGetStations() {
        assertNotNull(t.stations(), "Les stations ne devraient pas être nulles");
    }

    @Test
    void testGetRoutes() {
        assertNotNull(t.routes(), "Les routes ne devraient pas être nulles");
    }

    @Test
    void testGetTransfers() {
        assertNotNull(t.transfers(), "Les transferts ne devraient pas être nuls");
    }

    @Test
    void testStringTableNotEmpty() {
        List<String> stringTable = ((FileTimeTable) t).stringTable();
        assertNotNull(stringTable, "La table de chaînes ne devrait pas être nulle");
        assertFalse(stringTable.isEmpty(), "La table de chaînes ne devrait pas être vide");
    }

    @Test
    void testTripsForValidDate() {
        Trips trips = t.tripsFor(java.time.LocalDate.of(2025, 3, 18));
        assertNotNull(trips);
    }

    @Test
    void testConnectionsForValidDate() {
        Connections connections = t.connectionsFor(java.time.LocalDate.of(2025, 3, 17));
        assertNotNull(connections, "Les connexions pour cette date ne devraient pas être nulles");
        assertTrue(connections.size() > 0, "Il devrait y avoir au moins une connexion active");
    }

}