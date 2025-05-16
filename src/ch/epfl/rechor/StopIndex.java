package ch.epfl.rechor;

import java.awt.event.PaintEvent;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents an index of stops names on which researches can be done
 */
public final class StopIndex {
    private final List<String> stops;
    private final Map<String, String> aliases;

    /**
     * Constructor a StopIndex
     * @param stops the indexed list of station names
     * @param aliases a map associating aliases of stops to their main stop name
     */
    public StopIndex(List<String> stops, Map<String, String> aliases) {
        this.stops = List.copyOf(stops);
        this.aliases = Map.copyOf(aliases);

    }

    /**
     * @param query a query entered to search for a stop
     * @param max the max number of names to return
     * @return a list of the stops that match the query, sorted by descending relevance
     */
    public List<String> stopsMatching(String query, int max) {
        if (query == null) throw new NullPointerException("Query is null");
        if (query.isEmpty()) return stops.stream().limit(max).toList();

        List<String> matchings;

        List<String> subqueries = Arrays.asList(query.split("\s+"));


        boolean containsUppercase = query.chars().anyMatch(Character::isUpperCase);
        Pattern RE = Pattern.compile("[aceiou]");



        List<Pattern> patterns = subqueries.stream().map(p -> {
            String regex = Arrays.stream(RE.splitWithDelimiters(p, 0))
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
            return  Pattern.compile(regex, flags);
        }).toList();


        matchings = Stream.concat(stops.stream(), aliases.keySet().stream())
                .filter(s -> patterns.stream().allMatch(p -> p.matcher(s).find()))
                .toList();



        Map<String, Integer> scores = new TreeMap<>();

        matchings.forEach(s -> patterns.forEach(p -> {
            int score = 0;
            Matcher m = p.matcher(s);
            if (m.find()) {
                score += (int) (100.0 * p.toString().length() / s.length());
                int start = m.start();
                int end = m.end();
                if (start == 0 || !Character.isLetter(s.charAt(start - 1)))
                    score *= 4;
                else if (end == s.length() - 1 || !Character.isLetter(s.charAt(s.length() - 1)))
                    score *= 2;
                scores.merge(s, score, Integer::sum);
            }
        }));

        matchings = stops.stream()
                .filter(scores::containsKey)
                .filter( s -> scores.get(s)> 0)
                .sorted((s1, s2) -> scores.get(s1).compareTo(scores.get(s2)))
                //.sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .map(s -> aliases.getOrDefault(s, s))
                .distinct()
                .limit(max)
                .toList();

        return matchings;
    }

    record score(String stop, int score){}

}
