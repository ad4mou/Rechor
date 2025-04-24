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


public final class StopIndex {
    private final List<String> stops;
    private final Map<String, String> aliases;


    public StopIndex(List<String> stops, Map<String, String> aliases) {
        this.stops = List.copyOf(stops);
        this.aliases = Map.copyOf(aliases);

    }

    public List<String> stopsMatching(String query, int max) {
        List<String> matchings;

        List<String> subqueries = Arrays.asList(query.split(" "));
        System.out.println("Subqueries regex:");
        subqueries.forEach(System.out::println);
        boolean containsUppercase = query.chars().anyMatch(Character::isUpperCase);
        int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        Pattern RE = containsUppercase ? Pattern.compile("[aceiou]") : Pattern.compile("[aceiou]", flags);

        subqueries = subqueries.stream()
                .map(s -> Arrays.stream(RE.splitWithDelimiters(s, 10))
                        .map(x -> switch (x) {
                            case "a" -> "[aáàâä]";
                            case "c" -> "[cç]";
                            case "e" -> "[eéèêë]";
                            case "i" -> "[iíìîï]";
                            case "o" -> "[oóòôö]";
                            case "u" -> "[uúùûü]";
                            default -> Pattern.quote(x);
                        })
                        .collect(Collectors.joining()))
                .toList();

        List<Pattern> patterns = subqueries.stream().map(p -> Pattern.compile(p, flags)).toList();
        System.out.println("Compiled patterns:");
        patterns.forEach(p -> System.out.println("  - " + p.pattern()));

        matchings = Stream.concat(stops.stream(), aliases.keySet().stream())
                .filter(s -> patterns.stream().allMatch(p -> p.matcher(s).find()))
                .toList();

        System.out.println("Matchings:");
        matchings.forEach(System.out::println);

        Map<String, Integer> scores = new HashMap<>();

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

        matchings = scores.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .filter( entry -> entry.getValue() > 0)
                .distinct()
                .limit(max)
                .map(Map.Entry::getKey)
                .map(s -> aliases.getOrDefault(s, s))
                .distinct()
                .toList();


        return matchings;
    }

}
