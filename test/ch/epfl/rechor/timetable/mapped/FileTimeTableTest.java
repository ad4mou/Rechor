package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.TimeTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileTimeTableTest {

    private TimeTable t;

    @BeforeEach
    void setUp() throws IOException {
        Path timetable = Paths.get("/Users/sacha/Documents/Intellij/ba2/timetable");
        System.out.println("Chemin absolu utilisé : " + timetable.toAbsolutePath());
        t = FileTimeTable.in(Path.of(timetable.toAbsolutePath().toString()));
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

}