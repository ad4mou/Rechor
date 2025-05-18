package ch.epfl.rechor;

import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents a JSON document
 */
public sealed interface Json {

    /**
     * represents a JSON array
     * @param array the array of JSON data to convert
     */
    record JArray(List<Json> array) implements Json{
        @Override
        public String toString() {
            StringJoiner stringJoiner = new StringJoiner(",","[","]");
            for (Json json : array) stringJoiner.add(json.toString());
            return stringJoiner.toString();
        }
    }

    /**
     * represents a JSON object
     * @param map the map associating JSON Data with String to convert to JSON
     */
    record JObject(Map<Json, String> map) implements Json{
        @Override
        public String toString() {
            StringJoiner stringJoiner = new StringJoiner(",","{","}");
            map.forEach(( key, value) -> stringJoiner.add(key.toString() + ":"+ value));
            return stringJoiner.toString();
        }
    }

    /**
     * represents a JSON String
     * @param stringJson the String to convert to JSON
     */
    record JString(String stringJson) implements Json{
        @Override
        public String toString() {
            return "\"" + stringJson + "\"";
        }
    }

    /**
     * represents a JSON number
     * @param doubleJson the double number ton convert to JSON
     */
    record JNumber(double doubleJson) implements Json{
        @Override
        public String toString() {
            return String.valueOf(doubleJson);
        }
    }
}