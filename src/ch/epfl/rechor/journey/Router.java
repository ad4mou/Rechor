package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.*;

import java.time.LocalDate;
import java.util.Arrays;

import static ch.epfl.rechor.PackedRange.*;
import static ch.epfl.rechor.journey.PackedCriteria.*;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents an object that can calculate all the optimal journeys to reach a certain destination
 * @param timetable the timetable containing all the data
 */
public record Router(TimeTable timetable) {

    /**
     * @param date the date of all the optimal journeys, i.e. the date of the profile
     * @param arrStationId the arrival station id
     * @return the profile of all optimal journeys to reach the given destination at the given date
     */
    public Profile profile(LocalDate date, int arrStationId) {
//        System.out.println("connections size " + timetable.connectionsFor(date).size());

        Profile.Builder profile = new Profile.Builder(timetable, date, arrStationId); //profil vide
        Connections connections = timetable.connectionsFor(date);
        Transfers transfers = timetable.transfers();

        final int size = timetable.connectionsFor(date).size();

        int[] walkTime = new int[timetable.stations().size()];

        Arrays.fill(walkTime, -1);

        int arrivingAt = transfers.arrivingAt(arrStationId);

        for (int i = startInclusive(arrivingAt); i < endExclusive(arrivingAt); i++) {

            walkTime[transfers.depStationId(i)] = transfers.minutes(i);
        }


        int arrl;
        int tripl;
        int depl;

        ParetoFront.Builder stationFront;
        ParetoFront.Builder triplFront;

        for (int i = 0; i < size; i++) { //Pour chaque liaison l

            ParetoFront.Builder f = new ParetoFront.Builder();
            //f.clear();//frontière f vide
            arrl = timetable.stationId(connections.arrStopId(i)); //arrl
            int arrmins = connections.arrMins(i);
            //Option 1
            if (walkTime[arrl] != -1) { //s'il existe un changement
                f.add(arrmins + walkTime[arrl], 0, i);//ajout du tuple à f

            }

            //Option 2:
            tripl = connections.tripId(i); //trip(l)
            triplFront = profile.forTrip(tripl); //tripl front

             //ajout à f de tous les tuples de p[trpl]
            if (triplFront != null)  f.addAll(triplFront);


            //Option 3
            stationFront = profile.forStation(arrl);
            int payload = i;
            if (stationFront!= null){
                stationFront.forEach((long criteria) -> { //pour les tuples de p[arr(l)]
                    // h_dep(t) et h arr l
                    if (depMins(criteria) >= arrmins) {
                        f.add(arrMins(criteria), changes(criteria) + 1, payload);
                    }
                });
            }
            //

            if (f.isEmpty()) continue;
            //Mise à jour de la frontière de la course
            if ( triplFront != null) triplFront.addAll(f);
            else profile.setForTrip(tripl, f);

            //Mise à jour des frontières des gares
            depl = timetable.stationId(connections.depStopId(i));
            arrivingAt = transfers.arrivingAt(depl);



            stationFront = profile.forStation(timetable.stationId(connections.depStopId(i)));
            if ((stationFront != null) && stationFront.fullyDominates(f, connections.depMins(i))) continue;

            //  pour tous les changements c arrivant à dep(l):

            for (int j = startInclusive(arrivingAt); j < endExclusive(arrivingAt); j++) {
                int d = connections.depMins(i) - transfers.minutes(j);
                int depc = transfers.depStationId(j);

                if (profile.forStation(depc) == null)
                    profile.setForStation(depc, new ParetoFront.Builder());

                ParetoFront.Builder depcFront = profile.forStation(depc);
                //pour tous les tuples de f
                int dep = i;
                f.forEach((long criteria) -> {
                    int intStops = connections.tripPos(payload(criteria)) - connections.tripPos(dep);
                    int payload2 = Bits32_24_8.pack(dep, intStops);

                    depcFront.add(withDepMins(pack(arrMins(criteria), changes(criteria), payload2),
                                            d));

                });
            }
        }
        return profile.build();
    }

}
