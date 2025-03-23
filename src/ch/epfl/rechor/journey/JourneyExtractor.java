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


        final int finalArrStationId = profile.arrStationId(); // the destination
        ParetoFront paretof = profile.forStation(depStationId);

        List<Journey> journeys = new ArrayList<>(paretof.size());

        System.out.println("first front");
        System.out.println(paretof.toString());

        paretof.forEach((long criteria) -> {
            System.out.println(" the criteria is "+ paretof.printCriteria(criteria));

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

            List<Leg> legs = new ArrayList<>(PackedCriteria.changes(criteria)*2 -1); // the number of legs without initial and final foot legs


            int intstopNumber = Bits32_24_8.unpack8(payload);

            //nextc represents all the connection id from the departure one to the last one of the current leg
            int[] nextc = new int[intstopNumber + 1];
            nextc[0] = connectionId;
            for (int k = 1; k <= intstopNumber ; k++) {
                nextc[k] = connection.nextConnectionId(nextc[k-1]);
            }



            Stop arrStop = null;
            int arrId = 0;
            int arrConnectionId = 0; // to store this connection Id to create the Foot Leg
            int depId = TT.stationId(connection.depStopId(connectionId));
            Stop depStop = stop(station.name(depId),
                    TT.platformName(connectionId),
                    station.longitude(depId),
                    station.latitude(depId));

            // if necessary, add a Foot leg to the journey before the first Transport leg
            /*if (depStationId != depId) {
                legs.add(foot(stop(station.name(TT.stationId(depStationId)), TT.platformName(depStationId),
                                station.longitude(depStationId), station.latitude(depStationId)),
                        midnight.plusMinutes(PackedCriteria.depMins(criteria)),
                        stop(station.name(depId), TT.platformName(connection.depStopId(connectionId)),
                                station.longitude(depId), station.latitude(depId)),
                        midnight.plusMinutes(PackedCriteria.depMins(criteria) + transfers.minutesBetween(depStationId, depId))));
            }*/



            // loop to create the Journey
            for (int i = 0; i < PackedCriteria.changes(criteria); i++) {
                if (i > 0) {

                    //getting the pareto front of the next station to stop to
                    System.out.println(station.name(arrId));
                    ParetoFront next = profile.forStation(arrId);
                    System.out.println(next.toString());
                    criteria = next.get(PackedCriteria.arrMins(criteria), PackedCriteria.changes(criteria) - i);

                    intstopNumber = Bits32_24_8.unpack8(PackedCriteria.payload(criteria));
                    connectionId = Bits32_24_8.unpack24(PackedCriteria.payload(criteria));

                    //nextc represents all the connection id from the departure one to the last one of the current leg
                    nextc = new int[intstopNumber + 1];
                    nextc[0] = connectionId;
                    for (int k = 1; k <= intstopNumber; k++) {
                        nextc[k] = connection.nextConnectionId(nextc[k - 1]);
                    }

                    depId =  TT.stationId(connection.depStopId(connectionId));
                    depStop = stop(station.name(depId),
                            TT.platformName(connectionId),
                            station.longitude(depId),
                            station.latitude(depId));
                    System.out.println("arrival time of foot leg" + i +":       " +  connection.arrMins(arrConnectionId));
                    System.out.println("minutes between" +":       " +  transfers.minutesBetween(arrId, depId));
                    //Add the Foot Leg(arrId is the arrival station of the previous leg whereas depId is the departure of the next leg(so it is after)
                    legs.add(foot(arrStop, midnight.plusMinutes(connection.arrMins(arrConnectionId)), depStop,
                            midnight.plusMinutes(connection.arrMins(arrConnectionId) + transfers.minutesBetween(arrId, depId))));


                }

                arrConnectionId = nextc[intstopNumber];
                arrId = TT.stationId(connection.arrStopId(arrConnectionId));
                arrStop = stop(station.name(arrId),
                        TT.platformName(connection.arrStopId(nextc[intstopNumber])),
                        station.longitude(arrId),
                        station.latitude(arrId));



                List<Leg.IntermediateStop> intStops = new ArrayList<>();
                int j = 1;
                while (j <= intstopNumber) {
                    int intStationID = TT.stationId(connection.depStopId(nextc[j]));
                    intStops.add(
                            intStop(
                                    stop(station.name(intStationID),
                                            TT.platformName(connection.depStopId(nextc[j])),
                                            station.longitude(intStationID),
                                            station.latitude(intStationID)),

                                    midnight.plusMinutes(connection.arrMins(nextc[j] - 1)), midnight.plusMinutes(connection.depMins(nextc[j]))));
                    j++;
                }

                System.out.println(connectionId);
                System.out.println("departure time of transport leg" + (i+1) +":       " +  connection.depMins(connectionId));
                System.out.println("arrival time of transport leg" + (i + 1) +":       " +  connection.arrMins(arrConnectionId));
                legs.add(transport(
                        depStop,
                        midnight.plusMinutes(connection.depMins(connectionId)),
                        arrStop,
                        midnight.plusMinutes(connection.arrMins(arrConnectionId)),
                        intStops,
                        routes.vehicle(trips.routeId(connection.tripId(connectionId))),
                        routes.name(trips.routeId(connection.tripId(connectionId))),
                        trips.destination(connection.tripId(connectionId))));
            }

            /*if (finalArrStationId != arrId) {

                legs.add(foot(stop(station.name(arrId), TT.platformName(connection.arrStopId(arrConnectionId)),
                                station.longitude(arrId), station.latitude(arrId)),
                        midnight.plusMinutes(connection.arrMins(arrConnectionId)),
                        stop(station.name(finalArrStationId), TT.platformName(finalArrStationId),
                                station.longitude(finalArrStationId), station.latitude(finalArrStationId)),

                        midnight.plusMinutes(connection.arrMins(arrConnectionId)+ transfers.minutesBetween(arrId, finalArrStationId) )));
            }*/

            journeys.add(new Journey(legs));
            System.out.println(new Journey(legs).depTime());
            System.out.println("__________");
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
