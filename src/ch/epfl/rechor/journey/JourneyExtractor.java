package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.timetable.*;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public class JourneyExtractor {
    private JourneyExtractor(){}

    public static List<Journey> journeys(Profile profile, int depStationId) {


        int finalArrStationId = profile.arrStationId(); // the destination
        ParetoFront paretof = profile.forStation(depStationId);

        List<Journey> journeys = new ArrayList<>(paretof.size());


        paretof.forEach((long criteria) -> {

            //getting criteria's connection id
            int payload = PackedCriteria.payload(criteria);
            int connectionId = Bits32_24_8.unpack24(payload);

            // getting all the useful indexed data from the profile's timetable
            TimeTable TT = profile.timeTable();
            Stations station = TT.stations();
            Connections connection = TT.connectionsFor(profile.date());
            LocalDateTime midnight = profile.date().atTime(0, 0);
            Routes routes = TT.routes();
            Trips trips = TT.tripsFor(profile.date());
            Transfers transfers = TT.transfers();

            List<Leg> legs = new ArrayList<>(PackedCriteria.changes(criteria)*2 - 1 ); // the number of legs without initial and final foot legs


            int intstop = Bits32_24_8.unpack8(payload);

            int cindex = connectionId;
            //nextc represents all the connection id from the departure one to the last one of the current leg
            int[] nextc = new int[intstop];
            for (int k = 0; k < intstop; k++) {
                nextc[k] = connection.nextConnectionId(cindex);
                cindex = nextc[k];
            }



            Stop arrStop = null;
            Stop depStop = null;
            int arrId = 0;
            int depId = TT.stationId(connection.depStopId(nextc[0]));

            // if necessary, add a Foot leg to the journey before the first Transport leg
            if (depStationId != depId) {
                legs.add(foot(stop(station.name(TT.stationId(depStationId)), TT.platformName(depStationId),
                                station.longitude(depStationId), station.latitude(depStationId)),
                        midnight.plusMinutes(PackedCriteria.depMins(criteria)),
                        stop(station.name(depId), TT.platformName(connection.depStopId(nextc[0])),
                                station.longitude(depId), station.latitude(depId)),

                        midnight.plusMinutes(transfers.minutesBetween(depStationId, connection.depStopId(nextc[0])))));
            }

            // loop to create the Journey
            for (int i = 0; i < PackedCriteria.changes(criteria); i++) {
                if (i > 0) {

                    //getting the pareto front of the next station to stop to
                    ParetoFront next = profile.forStation(TT.stationId(connection.arrStopId(nextc[intstop - 1])));
                    criteria = next.get(PackedCriteria.arrMins(criteria), PackedCriteria.changes(criteria) - i);
                    intstop = Bits32_24_8.unpack8(PackedCriteria.payload(criteria));

                    connectionId = Bits32_24_8.unpack24(PackedCriteria.payload(criteria));

                    //nextc represents all the connection id from the departure one to the last one of the current leg
                    nextc = new int[intstop];
                    cindex = connectionId;
                    for (int k = 0; k < intstop; k++) {
                        nextc[k] = connection.nextConnectionId(cindex);
                        cindex = nextc[k];
                    }

                    depId =  TT.stationId(connection.depStopId(nextc[0]));
                    depStop = stop(station.name(depId),
                            TT.platformName(connection.depStopId(nextc[0])),
                            station.longitude(depId),
                            station.latitude(depId));

                    //Add the Foot Leg
                    legs.add(new Leg.Foot(arrStop, midnight.plusMinutes(connection.arrMins(nextc[intstop - 1])), depStop,
                            midnight.plusMinutes(transfers.minutesBetween(arrId, depId))));


                }

                arrId = TT.stationId(connection.arrStopId(nextc[intstop - 1]));
                arrStop = stop(station.name(arrId),
                        TT.platformName(connection.arrStopId(nextc[intstop-1])),
                        station.longitude(arrId),
                        station.latitude(arrId));

                List<Leg.IntermediateStop> intStops = new ArrayList<>();
                int j = 0;
                while (j < intstop) {
                    intStops.add(
                            intStop(
                                    stop(station.name(TT.stationId(connection.depStopId(nextc[j]))),
                                            TT.platformName(connection.depStopId(nextc[j])),
                                            station.longitude(TT.stationId(connection.depStopId(nextc[j]))),
                                            station.latitude(TT.stationId(connection.depStopId(nextc[j])))),
                                    midnight.plusMinutes(connection.arrMins(nextc[j])), midnight.plusMinutes(connection.depMins(nextc[j]))));
                    j++;
                }


                legs.add(transport(
                        stop(station.name(depId),
                                TT.platformName(connection.depStopId(nextc[0])),
                                station.longitude(depId),
                                station.latitude(depId)),

                        midnight.withMinute(connection.depMins(connectionId)),

                        arrStop,

                        midnight.withMinute(connection.arrMins(nextc[intstop - 1])),

                        intStops,
                        routes.vehicle(trips.routeId(connection.tripId(connectionId))),
                        routes.name(trips.routeId(connection.tripId(connectionId))),
                        trips.destination(connection.tripId(connectionId))));
            }
            if (finalArrStationId != arrId) {

                legs.add(foot(stop(station.name(arrId), TT.platformName(connection.arrStopId(nextc[intstop - 1])),
                                station.longitude(arrId), station.latitude(arrId)),
                        midnight.plusMinutes(PackedCriteria.depMins(criteria)),
                        stop(station.name(finalArrStationId), TT.platformName(finalArrStationId),
                                station.longitude(finalArrStationId), station.latitude(connection.depStopId(finalArrStationId))),

                        midnight.plusMinutes(transfers.minutesBetween(TT.stationId(connection.arrStopId(nextc[intstop - 1])), finalArrStationId))));
            }
            journeys.add(new Journey(legs));
        });

        journeys.sort(Comparator
                .comparing(Journey::depTime)
                .thenComparing(Journey::arrTime));

        return journeys;
    }



    //Méthodes pour rendre le code plus lisible
    private static Stop stop(String name, String platformName, double longitude, double latitude){
        return new Stop(name,platformName,longitude,latitude);
    }

    private static Leg.Transport transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime, List<Leg.IntermediateStop>
            intermediateStops, Vehicle vehicle, String route, String destination){
        return new Leg.Transport(depStop,depTime,arrStop,arrTime,intermediateStops,vehicle,route,destination);
    }

    private static Leg.Foot foot (Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime){
        return new Leg.Foot(depStop,depTime,arrStop, arrTime);
    }

    private static Leg.IntermediateStop intStop (Stop stop, LocalDateTime arrTime, LocalDateTime depTime){
        return new Leg.IntermediateStop(stop,arrTime,depTime);
    }
}
