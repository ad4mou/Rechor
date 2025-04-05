package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.*;

import javax.print.DocFlavor;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.IntStream;

import static ch.epfl.rechor.PackedRange.*;
import static ch.epfl.rechor.journey.PackedCriteria.*;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */


public record Router(TimeTable timeTable) {

    public Profile profile(LocalDate date, int arrStationId) {

        Profile.Builder profile = new Profile.Builder(timeTable, date, arrStationId);
        TimeTable TT = profile.build().timeTable();
        Connections connections = TT.connectionsFor(date);
        Transfers transfers = TT.transfers();
        Stations stations = TT.stations();

        final int size = timeTable.connectionsFor(date).size();

        int[] walkTime = new int[timeTable.stations().size()];

        Arrays.fill(walkTime, -1);
        int arrivingAt = transfers.arrivingAt(arrStationId);

        for (int i = startInclusive(arrivingAt); i < endExclusive(arrivingAt); i++) {
            walkTime[transfers.depStationId(i)] = transfers.minutes(i);
        }


        for (int i = 0; i < size; i++) {
            if (walkTime[TT.stationId(connections.arrStopId(i))] != -1) {
                System.out.printf("Connection %d: walkable to destination, arr at %d\n", i, connections.arrMins(i));
            }
            ParetoFront.Builder f = new ParetoFront.Builder();
            int stationId = timeTable.stationId(connections.arrStopId(i));
            if (walkTime[stationId] != -1) {
                int arrMins = connections.arrMins(i) +
                        transfers.minutesBetween(stationId, arrStationId);
                f.add(arrMins, 0, 0xFFFF_FFFF);
            }

            ParetoFront.Builder trip = profile.forTrip(connections.tripId(i));
            if (trip != null) {
                f.addAll(trip); // a voir si faut pas faire nextconnectionId
            }

            int arrMins = connections.arrMins(i);
            ParetoFront.Builder station = profile.forStation(stationId);
            if ( station!= null){
                station.forEach((long criteria) -> {
                    int dep = depMins(criteria);
                    if ( dep >= arrMins) {
                        f.add(dep, changes(criteria) + 1, 0xFFFF_FFFF);
                    }
                });
            }



            //ParetoFront.Builder trips = profile.forTrip(connections.tripId(i));

            if ( trip!= null){
                trip.addAll(f);
                profile.setForTrip(connections.tripId(i), trip);
            }
            else profile.setForTrip(connections.tripId(i), f);

            arrivingAt = transfers.arrivingAt(TT.stationId(connections.depStopId(i)));

            for (int j = startInclusive(arrivingAt); j < endExclusive(arrivingAt); j++) {
                int d = connections.depMins(i) - transfers.minutes(j);
                int depc = transfers.depStationId(j);
                f.forEach((long criteria) -> {
                    ParetoFront.Builder newc = profile.forStation(depc)
                            .add(withDepMins(pack(arrMins(criteria),
                            changes(criteria), 0xFFFFFFFF), d));

                    profile.setForStation(depc, newc);
                });
            }



        }
        int a = 0;
        return profile.build();
    }
}
