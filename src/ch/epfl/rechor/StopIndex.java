package ch.epfl.rechor;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * represents an index of stops names on which researches can be done
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class StopIndex {
    private final List<String> stops;
    private final Map<String, String> aliases;
    private static final Pattern regularExpression = Pattern.compile("[aceiou]");

    /**
     * Constructor of a StopIndex
     *
     * @param stops   the indexed array of station names
     * @param aliases a map associating aliases of stops to their main stop name
     */
    public StopIndex(List<String> stops, Map<String, String> aliases) {
        this.stops = List.copyOf(stops);
        this.aliases = Map.copyOf(aliases);
    }

    /**
     * returns a list of the stops that match the query, sorted by descending relevance
     *
     * @param query a query entered to search for a stop
     * @param max   the max number of names to return
     * @return a list of the stops that match the query, sorted by descending relevance
     */
    public List<String> stopsMatching(String query, int max) {

        List<String> subqueries = Arrays.asList(query.split("\\s+"));
        List<Pattern> patterns = subqueries.stream().map(p -> {
            String s = Arrays.stream(regularExpression.splitWithDelimiters(p, 0))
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
            int flags = p.equals(p.toLowerCase()) ? Pattern.CASE_INSENSITIVE |
                                                    Pattern.UNICODE_CASE : 0;
            return Pattern.compile(s, flags);
        }).toList();


        List<Score> scores = new ArrayList<>();
        stops.forEach(stop -> scores.add(score(stop, patterns)));
        aliases.keySet().forEach(alias -> scores.add(score(alias, patterns)));

        return scores.stream()
                .filter(Objects::nonNull)
                .map(score -> new Score(aliases.getOrDefault(score.stop, score.stop), score.score))
                .sorted((s1, s2) -> Integer.compare(s2.score, s1.score))
                .map(score -> score.stop)
                .distinct()
                .limit(max)
                .toList();
    }

    private Score score(String stop, List<Pattern> patterns) {
        int score = 0;
        for (Pattern pattern : patterns) {
            int subScore = 0;
            Matcher matcher = pattern.matcher(stop);
            if (!matcher.find()) return null;
            int start = matcher.start();
            int end = matcher.end();
            subScore += (int) (100.0 * (end - start) / stop.length());
            if (start == 0 || !Character.isLetter(stop.charAt(start - 1)))  subScore *= 4;
            if (end == stop.length() || !Character.isLetter(stop.charAt(end)))  subScore *= 2;
            score+=subScore;
        }
        return new Score(stop, score);
    }
    private record Score(String stop, int score) {}

}
