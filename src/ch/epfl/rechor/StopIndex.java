package ch.epfl.rechor;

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


    private List<Score> scores;

    /**
     * Constructor a StopIndex
     *
     * @param stops   the indexed list of station names
     * @param aliases a map associating aliases of stops to their main stop name
     */
    public StopIndex(List<String> stops, Map<String, String> aliases) {
        this.stops = List.copyOf(stops);
        this.aliases = Map.copyOf(aliases);

    }

    /**
     * @param query a query entered to search for a stop
     * @param max   the max number of names to return
     * @return a list of the stops that match the query, sorted by descending relevance
     */
    public List<String> stopsMatching(String query, int max) {
        //if (query == null) throw new NullPointerException("Query is null");
//        if (query.isEmpty()) return stops.stream().limit(max).toList();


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


        scores = new ArrayList<>();
        stops.forEach(s -> scores.add(score(s, patterns)));
        aliases.keySet().forEach(s -> scores.add(score(s, patterns)));

        scores = scores.stream()
                .filter(score -> score != null)
                .map( score -> new Score(aliases.getOrDefault(score.stop, score.stop), score.score) )
                .sorted((s1, s2) -> Integer.compare(s2.score, s1.score))
                .distinct()
                .limit(max)
                .toList();

        return scores.stream()
                .filter(score -> score != null)
                .map( score -> new Score(aliases.getOrDefault(score.stop, score.stop), score.score) )
                .sorted((s1, s2) -> Integer.compare(s2.score, s1.score))
                .distinct()
                .map( score -> score.stop)
                .limit(max)
                .toList();

    }

    private Score score(String stop, List<Pattern> patterns) {

        int score = 0;
        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(stop);
            if (matcher.find()) {
                int start = matcher.start();
                int end = matcher.end();
                score +=  100.0 *  (end - start) / stop.length();

                if (start == 0 || !Character.isLetter(stop.charAt(start - 1)))
                    score *= 4;
                else if (end == stop.length() || !Character.isLetter(stop.charAt(end)))
                    score *= 2;
            }
            else return null;
        }
        return new Score(stop, score);
}
public List<Score> getScores(){ return scores;}
record Score(String stop, int score) {
}

}
