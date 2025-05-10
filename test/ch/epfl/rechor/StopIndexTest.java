package ch.epfl.rechor;

import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class StopIndexTest {
    @Test
    void testBasicMatchOnPrimaryName() {
        List<String> stops = List.of("Lausanne", "Geneva", "Bern");
        Map<String, String> aliases = Map.of();
        StopIndex index = new StopIndex(stops, aliases);

        List<String> results = index.stopsMatching("laus", 10);
        assertEquals(List.of("Lausanne"), results);
    }

    @Test
    void testMatchWithAlias() {
        List<String> stops = List.of("Lausanne", "Geneva", "Bern");
        Map<String, String> aliases = Map.of("Losanna", "Lausanne");
        StopIndex index = new StopIndex(stops, aliases);

        List<String> results = index.stopsMatching("losanna", 10);
        assertEquals(List.of("Lausanne"), results);
    }

    @Test
    void withEmpty() throws Exception{
        TimeTable TT = new CachedTimeTable(FileTimeTable.in(Path.of("timetable-19")));
        Stations stations = TT.stations();
        List<String> stationNames = new ArrayList<>();
        for (int i = 0; i < stations.size(); i++) {
            stationNames.add(stations.name(i));
        }
        Collections.sort(stationNames);
        StopIndex stopIndex = new StopIndex(stationNames, new HashMap<>());

        System.out.println(stopIndex.stopsMatching("", 30));

    }

    @Test
    void testCaseInsensitivity() {
        List<String> stops = List.of("Lausanne", "Geneva", "Bern");
        Map<String, String> aliases = Map.of();
        StopIndex index = new StopIndex(stops, aliases);

        List<String> results = index.stopsMatching("gEnEvA", 10);
        assertEquals(List.of("Geneva"), results);
    }

    @Test
    void testMaxResultLimit() {
        List<String> stops = List.of("Lausanne", "Lausanne-Flon", "Lausanne-Ouchy", "Lausanne-Gare");
        Map<String, String> aliases = Map.of();
        StopIndex index = new StopIndex(stops, aliases);

        List<String> results = index.stopsMatching("lausanne", 2);
        assertEquals(2, results.size());
        assertTrue(results.contains("Lausanne"));
    }

    @Test
    void testNoDuplicatesFromAliases() {
        List<String> stops = List.of("Lausanne");
        Map<String, String> aliases = Map.of("Losanna", "Lausanne", "Lôzane", "Lausanne");
        StopIndex index = new StopIndex(stops, aliases);

        List<String> results = index.stopsMatching("losanna", 10);
        assertEquals(List.of("Lausanne"), results);

        results = index.stopsMatching("lôzane", 10);
        assertEquals(List.of("Lausanne"), results);
    }


    @Test
    void testNoMatchReturnsEmpty() {
        List<String> stops = List.of("Lausanne", "Geneva", "Bern");
        Map<String, String> aliases = Map.of();
        StopIndex index = new StopIndex(stops, aliases);

        List<String> results = index.stopsMatching("Zurich", 10);
        assertTrue(results.isEmpty());
    }

    @Test
    void testPartialMatchMultipleResults() {
        List<String> stops = List.of("Renens", "Renens-CFF", "Renens-Gare", "Bern");
        Map<String, String> aliases = Map.of();
        StopIndex index = new StopIndex(stops, aliases);

        List<String> results = index.stopsMatching("renens", 10);
        assertTrue(results.contains("Renens"));
        assertTrue(results.contains("Renens-CFF"));
        assertTrue(results.contains("Renens-Gare"));
        assertEquals(3, results.size());
    }

    @Test
    void testPartialMatchMultipleResults2() {
        List<String> stops = List.of("Mézières FR, village", "Mézières VD, village", "Mézery-près-Donneloye, village", "Charleville-Mézières","Paris");
        Map<String, String> aliases = Map.of();
        StopIndex index = new StopIndex(stops, aliases);

        List<String> results = index.stopsMatching("mez vil", 10);
        System.out.println(results);
        assertTrue(results.contains("Mézières VD, village"));
        assertTrue(results.contains("Mézières FR, village"));
        assertTrue(results.contains("Charleville-Mézières"));
        assertTrue(results.contains("Mézery-près-Donneloye, village"));
        assertEquals(4, results.size());
    }

}