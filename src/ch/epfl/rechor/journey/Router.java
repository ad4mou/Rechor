package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.timetable.*;
import java.time.LocalDate;
import java.util.Arrays;

import static ch.epfl.rechor.PackedRange.*;
import static ch.epfl.rechor.journey.PackedCriteria.*;

/**
 * represents an object that can calculate all the optimal journeys to reach a certain destination
 *
 * @param timetable the timetable containing all the data
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public record Router(TimeTable timetable) {

    /**
     * returns the profile of all optimal journeys to reach the given destination at the given date
     * uses the CSA Algorithm
     *
     * @param date the date of all the optimal journeys, i.e. the date of the profile
     * @param arrStationId the arrival station id
     * @return the profile of all optimal journeys to reach the given destination at the given date
     */
    public Profile profile(LocalDate date, int arrStationId) {

        Profile.Builder profile = new Profile.Builder(timetable, date, arrStationId);
        Connections connections = timetable.connectionsFor(date);
        Transfers transfers = timetable.transfers();

        final int size = timetable.connectionsFor(date).size();


        //making a list of all the transfers and their durations to go to the arrival station
        int[] walkTime = new int[timetable.stations().size()];
        Arrays.fill(walkTime, -1);
        int arrivingAt = transfers.arrivingAt(arrStationId);
        for (int i = startInclusive(arrivingAt); i < endExclusive(arrivingAt); i++)
            walkTime[transfers.depStationId(i)] = transfers.minutes(i);

        //declaring the variables to avoid creating too many instances
        int arrId;
        int tripId;
        int depId;
        ParetoFront.Builder stationFront;
        ParetoFront.Builder tripFront;

        for (int i = 0; i < size; i++) {
            int connection = i; //so that it can be used in the lambdas
            ParetoFront.Builder front = new ParetoFront.Builder();

            arrId = timetable.stationId(connections.arrStopId(connection));
            int arrMins = connections.arrMins(connection);

            //Option 1
            if (walkTime[arrId] != -1)
                front.add(arrMins + walkTime[arrId], 0, connection);

            //Option 2
            tripId = connections.tripId(connection);
            tripFront = profile.forTrip(tripId);
            if (tripFront != null)  front.addAll(tripFront);

            //Option 3
            stationFront = profile.forStation(arrId);
            if (stationFront!= null){
                stationFront.forEach((long criteria) -> {
                    if (depMins(criteria) >= arrMins)
                        front.add(arrMins(criteria), changes(criteria) + 1, connection);

                });
            }
            if (front.isEmpty()) continue;

            //Updating the Trips' Pareto Front
            if (tripFront != null) tripFront.addAll(front);
            else profile.setForTrip(tripId, front);

            depId = timetable.stationId(connections.depStopId(connection));
            stationFront = profile.forStation(depId);
            if ((stationFront != null)
                    && stationFront.fullyDominates(front, connections.depMins(connection)))
                                                                                        continue;

            //Updating the stations' Pareto Fronts
            arrivingAt = transfers.arrivingAt(depId);
            for (int j = startInclusive(arrivingAt); j < endExclusive(arrivingAt); j++) {
                int d = connections.depMins(connection) - transfers.minutes(j);
                depId = transfers.depStationId(j);

                if (profile.forStation(depId) == null)
                    profile.setForStation(depId, new ParetoFront.Builder());

                ParetoFront.Builder depTransferFront = profile.forStation(depId);

                front.forEach((long criteria) -> {
                    int intStops = connections.tripPos(payload(criteria))
                                                - connections.tripPos(connection);
                    int payload = Bits32_24_8.pack(connection, intStops);

                    depTransferFront.add(withDepMins(pack(arrMins(criteria),
                                            changes(criteria), payload), d));

                });
            }
        }
        return profile.build();
    }

}
