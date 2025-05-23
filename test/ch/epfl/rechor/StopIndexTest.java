package ch.epfl.rechor;

import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.StationAliases;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
        TimeTable timetable = new CachedTimeTable(FileTimeTable.in(Path.of("timetable-19")));

        Stations stations = timetable.stations();
        List<String> stationNames = new ArrayList<>();
        StationAliases aliases = timetable.stationAliases();
        Map<String, String> map = new TreeMap<>();

        for (int i = 0; i < stations.size(); i++) {
            stationNames.add(stations.name(i));
        }
        Collections.sort(stationNames);

        for (int i = 0; i < aliases.size(); i++) {
            map.put(aliases.alias(i), aliases.stationName(i));
        }

        String query = "bern";
        List<String> subqueries = Arrays.asList(query.split("\s+"));

        Pattern RE = Pattern.compile("[aceiou]");

        List<Pattern> patterns = subqueries.stream().map(p -> {
            String s = Arrays.stream(RE.splitWithDelimiters(p, 0))
                    .map(x -> switch (x) {
                        case "a" -> "[aáàâä]";
                        case "c" -> "[cç]";
                        case "e" -> "[eéèêë]";
                        case "i" -> "[iíìîï]";
                        case "o" -> "[oóòôö]";
                        case "u" -> "[uúùûü]";
                        default -> Pattern.quote(x);
                    })
                    .collect(Collectors.joining());
            int flags = p.equals(p.toLowerCase()) ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0;
            return Pattern.compile(s, flags);
        }).toList();

        StopIndex stopIndex = new StopIndex(stationNames, map);
        stopIndex.stopsMatching("lausanne gare", 30);
        System.out.println("stopIndex = " + stopIndex.scores);






        String stop = "Bern Matte";
        String stop2 = "Bern, Zent";
        System.out.println(stop.length());
        System.out.println(stop2.length());

        int score = 0;
        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(stop);
            if (matcher.find()) {
                int start = matcher.start();
                int end = matcher.end();
                score +=  100.0 *  (end - start) / stop.length();
                System.out.println(score);


                if (start == 0 || !Character.isLetter(stop.charAt(start - 1))) {
                    score *= 4;
                }
                if (end == stop.length() || !Character.isLetter(stop.charAt(end))) {
                    score *= 2;
                }
            }
        }


//        System.out.println(stopIndex.stopsMatching(query, 30));
//        System.out.println("scores = " + stopIndex.getScores().stream().limit(30).toList());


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