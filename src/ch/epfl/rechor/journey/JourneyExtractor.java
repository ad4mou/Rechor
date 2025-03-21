package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.timetable.*;
import ch.epfl.rechor.timetable.mapped.BufferedStations;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public class JourneyExtractor {
    private JourneyExtractor(){}

    private static Stop stop(String name, String platformName, double longitude, double latitude){
        return new Stop(name,platformName,longitude,latitude);
    }
    //Methode pour rendre le code plus lisible
    private static Leg.Transport transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime, List<Leg.IntermediateStop>
            intermediateStops, Vehicle vehicle, String route, String destination){
        return new Leg.Transport(depStop,depTime,arrStop,arrTime,intermediateStops,vehicle,route,destination);
    }
    //Methode pour rendre le code plus lisible
    private static Leg.Foot foot (Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime){
        return new Leg.Foot(depStop,depTime,arrStop, arrTime);
    }

    //Methode pour rendre le code plus lisible
    private static Leg.IntermediateStop intStop (Stop stop, LocalDateTime arrTime, LocalDateTime depTime){
        return new Leg.IntermediateStop(stop,arrTime,depTime);
    }


    public static List<Journey> journeys(Profile profile, int depStationId) {
        List<Journey> journeys = new ArrayList<>();

        Profile pf = profile;
        int arrStationId = pf.arrStationId();
        ParetoFront paretof = pf.forStation(depStationId);


        paretof.forEach((long criteria) -> {
            int payload = PackedCriteria.payload(criteria);
            int cid = Bits32_24_8.unpack24(payload);

            List<Leg> legs = new ArrayList<>();
            Stations station = pf.timeTable().stations();
            Platforms platform = pf.timeTable().platforms();
            Connections connection = pf.timeTable().connectionsFor(pf.date());
            LocalDateTime midnight = pf.date().atTime(0, 0);
            Routes routes = pf.timeTable().routes();
            Trips trips = pf.timeTable().tripsFor(pf.date());
            Transfers transfers = pf.timeTable().transfers();
            TimeTable timeTable = pf.timeTable();


            int cindex = cid;
            int intstop = Bits32_24_8.unpack8(payload);
            int[] nextc = new int[intstop];
            for (int a : nextc) {
                a = connection.nextConnectionId(cindex);
                cindex = a;
            }
            if (depStationId != timeTable.stationId(connection.depStopId(nextc[0]))) {
                legs.add(foot(stop(station.name(timeTable.stationId(depStationId)), timeTable.platformName(depStationId),
                                station.longitude(depStationId), station.latitude(depStationId)),
                        midnight.plusMinutes(PackedCriteria.depMins(criteria)),
                        stop(station.name(timeTable.stationId(connection.depStopId(nextc[0]))), timeTable.platformName(connection.depStopId(nextc[0])),
                                station.longitude(connection.depStopId(nextc[0])), station.latitude(connection.depStopId(nextc[0]))),

                        midnight.plusMinutes(transfers.minutesBetween(depStationId, connection.depStopId(nextc[0])))));
            }

            Stop arrStop = null;
            Stop depStop = null;
            int arrId = 0;
            int depId = timeTable.stationId(connection.depStopId(nextc[0]));
            for (int i = 0; i < PackedCriteria.changes(criteria); i++) {
                if (i > 0) {

                    ParetoFront next = pf.forStation(connection.arrStopId(nextc[intstop - 1]));
                    criteria = next.get(PackedCriteria.arrMins(criteria), PackedCriteria.changes(criteria) - i);
                    intstop = Bits32_24_8.unpack8(PackedCriteria.payload(criteria));

                    cid = Bits32_24_8.unpack24(PackedCriteria.payload(criteria));
                    nextc = new int[intstop];

                    for (int a : nextc) {
                        a = connection.nextConnectionId(cid);
                        cid = a;
                    }

                    depId =  timeTable.stationId(connection.depStopId(nextc[0]));
                    depStop = stop(station.name(depId),
                            timeTable.platformName(connection.depStopId(nextc[0])),
                            station.longitude(depId),
                            station.latitude(depId));
                    //Add the Foot Leg
                    legs.add(new Leg.Foot(arrStop, midnight.plusMinutes(connection.arrMins(nextc[intstop - 1])), depStop,
                            midnight.plusMinutes(transfers.minutesBetween(arrId, depId))));


                }

                arrId = timeTable.stationId(connection.arrStopId(nextc[intstop - 1]));
                arrStop = stop(station.name(arrId),
                        timeTable.platformName(connection.arrStopId(nextc[intstop-1])),
                        station.longitude(arrId),
                        station.latitude(arrId));

                List<Leg.IntermediateStop> intStops = new ArrayList<>();
                int j = 0;
                while (j < intstop) {
                    intStops.add(
                            intStop(
                                    stop(station.name(timeTable.stationId(connection.depStopId(nextc[j]))),
                                            timeTable.platformName(connection.depStopId(nextc[j])),
                                            station.longitude(timeTable.stationId(connection.depStopId(nextc[j]))),
                                            station.latitude(timeTable.stationId(connection.depStopId(nextc[j])))),
                                    midnight.plusMinutes(connection.arrMins(nextc[j])), midnight.plusMinutes(connection.depMins(nextc[j]))));
                    j++;
                }


                legs.add(transport(
                        stop(station.name(depId),
                                timeTable.platformName(connection.depStopId(nextc[0])),
                                station.longitude(depId),
                                station.latitude(depId)),

                        midnight.withMinute(connection.depMins(cid)),

                        arrStop,

                        midnight.withMinute(connection.arrMins(nextc[intstop - 1])),

                        intStops,
                        routes.vehicle(trips.routeId(connection.tripId(cid))),
                        routes.name(trips.routeId(connection.tripId(cid))),
                        trips.destination(connection.tripId(cid))));


            }


            if (arrStationId != connection.arrStopId(nextc[intstop - 1])) {

                legs.add(foot(stop(station.name(timeTable.stationId(connection.arrStopId(nextc[intstop - 1]))), timeTable.platformName(connection.arrStopId(nextc[intstop - 1])),
                                station.longitude(timeTable.stationId(connection.arrStopId(nextc[intstop - 1]))), station.latitude(timeTable.stationId(connection.arrStopId(nextc[intstop - 1])))),
                        midnight.plusMinutes(PackedCriteria.depMins(criteria)),
                        stop(station.name(arrStationId), timeTable.platformName(arrStationId),
                                station.longitude(arrStationId), station.latitude(connection.depStopId(arrStationId))),

                        midnight.plusMinutes(transfers.minutesBetween(timeTable.stationId(connection.arrStopId(nextc[intstop - 1])), arrStationId))));
            }
            journeys.add(new Journey(legs));
        });

        journeys.sort(Comparator
                .comparing(Journey::depTime)
                .thenComparing(Journey::arrTime));
        return journeys;
    }
}
