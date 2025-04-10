package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.*;

import javax.crypto.spec.PSource;
import javax.print.DocFlavor;
import javax.sound.midi.Soundbank;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.IntStream;

import static ch.epfl.rechor.PackedRange.*;
import static ch.epfl.rechor.journey.PackedCriteria.*;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */


public record Router(TimeTable TT) {

    public Profile profile(LocalDate date, int arrStationId) {

        Profile.Builder profile = new Profile.Builder(TT, date, arrStationId); //profil vide
        Connections connections = TT.connectionsFor(date);
        Transfers transfers = TT.transfers();

        final int size = TT.connectionsFor(date).size();

        int[] walkTime = new int[TT.stations().size()];

        Arrays.fill(walkTime, -1);

        int arrivingAt = transfers.arrivingAt(arrStationId);
        for (int i = startInclusive(arrivingAt); i < endExclusive(arrivingAt); i++) {
            walkTime[transfers.depStationId(i)] = transfers.minutes(i);
        }

        ParetoFront.Builder f = new ParetoFront.Builder();
        int arrl;
        int tripl;
        int depl;
        ParetoFront.Builder stationFront;
        ParetoFront.Builder triplFront;

        for (int i = 0; i < size; i++) { //Pour chaque liaison l

            f.clear();//frontière f vide
            arrl = TT.stationId(connections.arrStopId(i)); //arrl
            int arrmins = connections.arrMins(i);
            //Option 1
            if (walkTime[arrl] != -1) { //s'il existe un changement
                f.add(arrmins + walkTime[arrl], 0, 0xFFFF_FFFF); //ajout du tuple à f
            }

            //Option 2:
            tripl = connections.tripId(i); //trip(l)
            triplFront = profile.forTrip(tripl); //tripl front

             //ajout à f de tous les tuples de p[trpl]
            if (triplFront != null)  f.addAll(triplFront);


            //Option 3
            stationFront = profile.forStation(arrl);
            if (stationFront!= null){
                stationFront.forEach((long criteria) -> { //pour les tuples de p[arr(l)]
                    // h_dep(t) et h arr l
                    if (depMins(criteria) >= arrmins) {
                        f.add(arrMins(criteria), changes(criteria) + 1, 0xFFFF_FFFF);
                    }
                });
            }

            //Mise à jour de la frontière de la course
            if ( triplFront != null) triplFront.addAll(f);
            else profile.setForTrip(tripl, new ParetoFront.Builder(f));

            //Mise à jour des frontières des gares
            depl = TT.stationId(connections.depStopId(i));
            arrivingAt = transfers.arrivingAt(depl);

            //  pour tous les changements c arrivant à dep(l):

            for (int j = startInclusive(arrivingAt); j < endExclusive(arrivingAt); j++) {
                int d = connections.depMins(i) - transfers.minutes(j);
                int depc = transfers.depStationId(j);
                //pour tous les tuples de f
                ParetoFront.Builder depcFront = profile.forStation(depc);
                f.forEach((long criteria) -> {
                    long newValue = withDepMins(pack(arrMins(criteria), changes(criteria), 0xFFFFFFFF), d);
                    if (depcFront != null) depcFront.add(newValue);
                    else profile.setForStation(depc, new ParetoFront.Builder().add(newValue));
                });


            }
        }

        return profile.build();
    }
}
