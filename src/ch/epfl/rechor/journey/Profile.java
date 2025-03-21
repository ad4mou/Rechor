package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

public final record Profile (TimeTable timeTable, LocalDate date,int arrStationId, List<ParetoFront> stationFront) {
    public Profile{
    stationFront = List.copyOf(stationFront);
    }
    public Connections connections(){
        return timeTable.connectionsFor(date);
    }

    public Trips trips(){
        return timeTable.tripsFor(date);
    }

    public ParetoFront forStation(int stationId){
        Preconditions.checkArgument(stationId >= 0 && stationId < stationFront.size());
        return stationFront.get(stationId);
    }

    public final static class Builder{
        private final TimeTable timeTable;
        private final LocalDate date;
        private final int arrStationId;
        private final ParetoFront.Builder[] stationBuilder, tripBuilder;

        public Builder(TimeTable timeTable, LocalDate date, int arrStationId){
            this.timeTable = timeTable;
            this.date = date;
            this.arrStationId = arrStationId;
            stationBuilder = new ParetoFront.Builder[timeTable.stations().size()];
            tripBuilder = new ParetoFront.Builder[timeTable.tripsFor(date).size()];
        }

        public ParetoFront.Builder forStation(int stationId){
            return stationBuilder[stationId]; // will throw IndexOutOfBounds if index is invalid
        }

        public void setForStation(int stationId, ParetoFront.Builder builder){
            stationBuilder[stationId] = builder;// will throw IndexOutOfBounds if index is invalid
        }

        public ParetoFront.Builder forTrip(int tripId){
            return tripBuilder[tripId]; // will throw IndexOutOfBounds if index is invalid
        }

        public void setForTrip(int tripId, ParetoFront.Builder builder){
            tripBuilder[tripId] = builder;// will throw IndexOutOfBounds if index is invalid
        }

        public Profile build(){
            ParetoFront[] stationFront = new ParetoFront[timeTable.stations().size()]; // ArrayList ou pas ?
            for(int i =0; i< stationFront.length; i++){
                if (stationBuilder[i] == null) stationFront[i] = ParetoFront.EMPTY ;
                else stationFront[i] = stationBuilder[i].build();
            }
            return new Profile(timeTable, date, arrStationId, Arrays.asList(stationFront) );
        }

    }


}
