package ch.epfl.rechor.journey;

import ch.epfl.rechor.Json;

import java.util.*;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */


public class JourneyGeoJsonConverter {
    private JourneyGeoJsonConverter() {}

    public static String toGeoJson(Journey journey) {

        List<Json> coordinates = new ArrayList<>();

        journey.legs().forEach((l) -> {
            coordinates.add(position(l.depStop()));

            if (l instanceof Journey.Leg.Transport)
                l.intermediateStops().forEach( i -> coordinates.add(position(i.stop())));

            coordinates.add(position(l.arrStop()));
        });

        Json.JArray array = new Json.JArray(coordinates.stream().distinct().toList());

        Map<Json, String> map = new HashMap<>();
        Json type = new Json.JString("type");
        map.put(type, "\"LineString\"");// ca marceh pas car pas bon ordre mais surout il faut
        // les guillmet ocmme dans l exemple

        Json coords = new Json.JString("coordinates");
        map.put(coords, array.toString());

        Json.JObject object = new Json.JObject(map);

        return object.toString().replaceAll("\\s+", "");

    }

    private static Json.JArray position(Stop stop){

        Json.JNumber longitude = new Json.JNumber(Math.round(stop.longitude() * 100000.0) / 100000.0);
        Json.JNumber latitude = new Json.JNumber(Math.round(stop.latitude() * 100000.0) / 100000.0);
        return new Json.JArray(List.of(longitude, latitude));
    }



}
