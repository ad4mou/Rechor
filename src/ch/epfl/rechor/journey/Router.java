package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.TimeTable;

import java.time.LocalDate;
import java.util.Arrays;

import static ch.epfl.rechor.PackedRange.*;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */



public record Router(TimeTable timeTable){

    public Profile profile(LocalDate date, int arrStationId){
        Profile.Builder profile = new Profile.Builder(timeTable, date, arrStationId);

        int[] walkTime = new int[timeTable.stations().size()];

        Arrays.fill(walkTime, -1);
        int arrivingAt = timeTable.transfers().arrivingAt(arrStationId);
        for (int i = startInclusive(arrivingAt); i < endExclusive(arrivingAt); i++) {
            walkTime[i] = timeTable.transfers().minutesBetween(i, arrStationId);
        }

        for (int i = 0; i < timeTable.connectionsFor(date).size(); i++){
            ParetoFront.Builder f = new ParetoFront.Builder();




        }
        return profile.build();
    }
}
