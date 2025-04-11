package ch.epfl.rechor;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class StopIndex {
    private final List<String> string;
    private final Map<String, String> map;


    public StopIndex(List<String> string, Map<String, String> map){
        this.string = List.copyOf(string);
        this.map = Map.copyOf(map);

    }

    public List<String> stopsMatching (Pattern request, int maxStops){

        return null;
    }

}
