package ch.epfl.rechor.journey;

import ch.epfl.rechor.Json;
import ch.epfl.rechor.Json.*;
import java.util.*;

/**
 * represents a tool to convert a Journey to a GeoJSON document
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class JourneyGeoJsonConverter {
    private static final Map<Json, String> map = createMap();
    private static final Json coords = new JString("coordinates");

    /**
     * private constructor to prevent instanciation
     */
    private JourneyGeoJsonConverter() {
    }

    /**
     * returns the journey as a string in format GeoJSON.
     *
     * @param journey the journey to convert
     * @return the journey as a string in format GeoJSON
     */
    public static String toGeoJson(Journey journey) {
        List<Json> coordinates = journey.legs().stream().flatMap(leg -> {
                    List<Json> legCoordinates = new ArrayList<>();
                    legCoordinates.add(position(leg.depStop()));
                    if (leg instanceof Journey.Leg.Transport)
                        leg.intermediateStops().forEach(i ->
                                legCoordinates.add(position(i.stop())));
                    legCoordinates.add(position(leg.arrStop()));
                    return legCoordinates.stream();
                })
                .distinct()
                .toList();
        JArray array = new JArray(coordinates);
        map.put(coords, array.toString());
        JObject object = new JObject(map);

        return object.toString().replaceAll("\\s+", ""); //removing whitespaces
    }

    /**
     * returns the position of the stop as a JArray containing its latitude and longitude
     *
     * @param stop a stop
     * @return the position of the stop as a JArray containing its latitude and longitude
     */
    private static JArray position(Stop stop) {
        JNumber longitude = new JNumber(Math.round(stop.longitude() * 100000.0) / 100000.0);
        JNumber latitude = new JNumber(Math.round(stop.latitude() * 100000.0) / 100000.0);
        return new JArray(List.of(longitude, latitude));
    }
    /**
     * Creates the map to create the JObject, adds only the constant part of it
     */
    private static Map<Json, String> createMap(){
        Map<Json, String> map = new HashMap<>();
        Json type = new JString("type");
        Json line = new JString("LineString");
        map.put(type, line.toString());
        return map;
    }
}
