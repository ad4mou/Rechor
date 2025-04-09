package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.*;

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


        for (int i = 0; i < size; i++) { //Pour chaque liaison l
            /*if (walkTime[TT.stationId(connections.arrStopId(i))] != -1) {
                System.out.printf("Connection %d: walkable to destination, arr at %d\n", i, connections.arrMins(i));
            }*/

            ParetoFront.Builder f = new ParetoFront.Builder(); //frontière f vide
            int arrl = TT.stationId(connections.arrStopId(i));

            //Option 1
            if (walkTime[arrl] != -1) { //s'il existe un changement
                int arrMins = connections.arrMins(i) + walkTime[arrl];
                f.add(arrMins, 0, 0xFFFF_FFFF); //ajout du tuple à f
            }

            //Option 2:
            int tripl = connections.tripId(i);
            ParetoFront.Builder triplFront = profile.forTrip(tripl);
            if (triplFront != null) { //ajout à f de tous les tuples de p[trpl]
                f.addAll(triplFront); // a voir si faut pas faire nextconnectionId
            }


            //Option 3
            int harrl = connections.arrMins(i);
            ParetoFront.Builder arrlFront = profile.forStation(arrl);
            if ( arrlFront!= null){
                arrlFront.forEach((long criteria) -> { //pour les tuples de p[arr(l)]
                    int hdept = depMins(criteria); // h_dep(t)
                    if ( hdept >= harrl) {
                        System.out.println(changes(criteria));
                        f.add(hdept, changes(criteria) + 1, 0xFFFF_FFFF);
                    }
                });
            }

            //Mise à jour de la frontière de la course
            if ( triplFront != null) triplFront.addAll(f);
            else profile.setForTrip(tripl, new ParetoFront.Builder(f));

            //Mise à jour des frontières des gares
            int depl = TT.stationId(connections.depStopId(i));
            arrivingAt = transfers.arrivingAt(depl);

            //  pour tous les changements c arrivant à dep(l):
            for (int j = startInclusive(arrivingAt); j < endExclusive(arrivingAt); j++) {
                int d = connections.depMins(i) - transfers.minutes(j);
                int depc = transfers.depStationId(j); //sur que c'est ca depc ???
                //pour tous les tuples de f
                f.forEach((long criteria) -> {
                    ParetoFront.Builder depcFront = profile.forStation(depc);
                    long newValue = withDepMins(pack(arrMins(criteria), changes(criteria), 0xFFFFFFFF), d);

                    if (depcFront != null) depcFront.add(newValue);
                    else profile.setForStation(depc, new ParetoFront.Builder().add(newValue));
                });
            }
        }

        return profile.build();
    }
}
