package ch.epfl.rechor;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class StopIndex {
    private final List<String> stops;
    private final Map<String, String> aliases;


    public StopIndex(List<String> stops, Map<String, String> aliases){
        this.stops = List.copyOf(stops);
        this.aliases = Map.copyOf(aliases);

    }

    public List<String> stopsMatching (String query, int max){
        List<String> matchings = new ArrayList<>();

        List<String> subqueries = Arrays.asList(query.split(" "));

        subqueries.forEach( s -> {

            s.splitWithDelimiters()
        });











        return null;
    }

}
