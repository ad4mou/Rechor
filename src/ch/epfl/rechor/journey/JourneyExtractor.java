package ch.epfl.rechor.journey;


import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.timetable.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static ch.epfl.rechor.Bits32_24_8.*;
import static ch.epfl.rechor.journey.PackedCriteria.*;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents a Journey Extractor, create Journeys from a Profile
 */
public class JourneyExtractor {
    private JourneyExtractor() {}

    /**
     * Extracts a array of journeys from the given profile starting at the specified departure
     * stations
     * @param profile      The profile containing the timetable and pareto fronts
     * @param depStationId The ID of the departure stations
     * @return A sorted array of journeys starting from the given stations
     */
    public static List<Journey> journeys(Profile profile, int depStationId) {

        final int finalArrStationId = profile.arrStationId(); // the destination
        ParetoFront front = profile.forStation(depStationId);
        List<Journey> journeys = new ArrayList<>(front.size());

        front.forEach((long criteria) -> {

            final int changes = changes(criteria);

            // getting all the useful indexed data from the profile's timetable
            TimeTable timetable = profile.timeTable();
            Stations stations = timetable.stations();
            Connections connections = timetable.connectionsFor(profile.date());
            LocalDateTime midnight = profile.date().atTime(0, 0);
            Routes routes = timetable.routes();
            Trips trips = timetable.tripsFor(profile.date());
            Transfers transfers = timetable.transfers();

            List<Leg> legs = new ArrayList<>(changes * 2 + 1);
            int arrId = 0;
            int arrConnectionId = 0;
            int arrStopId = 0;

            // loop to create the Journey
            for (int i = 0; i <= changes; i++) {

                //getting the pareto front of the next stations to know where to go
                if (i > 0) {
                    ParetoFront next = profile.forStation(arrId);
                    criteria = next.get(arrMins(criteria), changes - i);
                }

                int intStopNumber = unpack8(payload(criteria));
                int connectionId = unpack24(payload(criteria));

                //nextc represents all the connection indexes from the departure one
                // to the last one of the current leg
                int[] nextc = new int[intStopNumber + 1];
                nextc[0] = connectionId;
                for (int k = 1; k <= intStopNumber; k++) {
                    nextc[k] = connections.nextConnectionId(nextc[k - 1]);
                }

                int depStopId = connections.depStopId(connectionId);
                int depId = timetable.stationId(depStopId);
                Stop depStop = stop(depId, depStopId, timetable, stations);

                // if necessary, add a Foot leg to the journey before the first Transport leg
                if ((i == 0) && (depStationId != depId)) {
                    legs.add(foot(depStationId, depStationId, depId,
                                connections.depStopId(connectionId), depMins(criteria),
                                timetable, stations, transfers, midnight));
                }

                //Add a Foot Leg for the transfer between transports
                else if (i > 0) {
                    legs.add(foot(arrId, arrStopId, depId,
                            connections.depStopId(connectionId),
                            connections.arrMins(arrConnectionId), timetable, stations, transfers,
                            midnight));
                }

                arrConnectionId = nextc[intStopNumber];
                arrStopId = connections.arrStopId(nextc[intStopNumber]);
                arrId = timetable.stationId(arrStopId);

                Stop arrStop = stop(arrId, arrStopId, timetable, stations);

                //creating the intermediate stops of the Transport Leg
                List<Leg.IntermediateStop> intStops = new ArrayList<>();
                int j = 1;
                while (j <= intStopNumber) {
                    int intStationID = timetable.stationId(connections.depStopId(nextc[j]));
                    intStops.add(intStop(intStationID, nextc[j - 1], nextc[j], timetable, stations,
                            connections, midnight));
                    j++;
                }

                legs.add(transport(depStop, connectionId, arrStop, arrConnectionId, intStops,
                        connections, routes, trips, midnight));

                // if necessary, add a Foot leg at the end of the journey
                if ((i == changes) && (arrId != finalArrStationId)) {
                    legs.add(foot(arrId, arrStopId,
                            finalArrStationId, finalArrStationId,
                            connections.arrMins(arrConnectionId), timetable, stations, transfers,
                            midnight));
                }
            }
            journeys.add(new Journey(legs));
        });
        journeys.sort(Comparator
                    .comparing(Journey::depTime)
                    .thenComparing(Journey::arrTime));
        return journeys;
    }


    //Methods to make the code more readable
    private static Stop stop(int stationId, int stopId, TimeTable timetable, Stations stations) {
        String station = stations.name(stationId);
        String platform = timetable.platformName(stopId);
        double longitude = stations.longitude(stationId);
        double latitude = stations.latitude(stationId);
        return new Stop(station, platform, longitude, latitude);
    }

    private static Leg.Transport transport(Stop depStop, int connectionId, Stop arrStop,
                                           int arrConnectionId, List<Leg.IntermediateStop> intStops,
                                           Connections connections, Routes routes, Trips trips,
                                           LocalDateTime midnight) {
        LocalDateTime depTime = midnight.plusMinutes(connections.depMins(connectionId));
        LocalDateTime arrTime = midnight.plusMinutes(connections.arrMins(arrConnectionId));
        Vehicle vehicle = routes.vehicle(trips.routeId(connections.tripId(connectionId)));
        String route = routes.name(trips.routeId(connections.tripId(connectionId)));
        String destination = trips.destination(connections.tripId(connectionId));

        return new Leg.Transport(depStop, depTime, arrStop,arrTime, intStops, vehicle,
                        route,destination);
    }

    private static Leg.Foot foot(int depId, int depStopId, int arrId, int arrStopId,
                                 int depMins, TimeTable timetable, Stations stations,
                                 Transfers transfers, LocalDateTime midnight) {
        Stop depStop = stop(depId, depStopId, timetable, stations);
        LocalDateTime depTime = midnight.plusMinutes(depMins);
        Stop arrStop = stop(arrId, arrStopId, timetable, stations);
        LocalDateTime arrTime = midnight.plusMinutes(depMins +
                    transfers.minutesBetween(depId, arrId));

        return new Leg.Foot(depStop, depTime, arrStop, arrTime);

    }

    private static Leg.IntermediateStop intStop(int intStationID, int arrivingConnection,
                                                int departingConnection, TimeTable timetable,
                                                Stations stations, Connections connections,
                                                LocalDateTime midnight) {
        Stop intStop = stop(intStationID, connections.depStopId(departingConnection), timetable, stations);
        LocalDateTime arrTime = midnight.plusMinutes(connections.arrMins(arrivingConnection)) ;
        LocalDateTime depTime = midnight.plusMinutes(connections.depMins(departingConnection));

        return new Leg.IntermediateStop(intStop, arrTime, depTime);
    }
}
