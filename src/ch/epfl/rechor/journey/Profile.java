package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;

import java.time.LocalDate;
import java.util.ArrayList;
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
        private TimeTable timeTable;
        private LocalDate date;
        private int arrStationId;
        private ParetoFront.Builder[] stationBuilder, tripBuilder;

        public Builder(TimeTable timeTable, LocalDate date, int arrStationId){
            this.timeTable = timeTable;
            this.date = date;
            this.arrStationId = arrStationId;
            stationBuilder = new ParetoFront.Builder[10]; // Quelle taille ? stationFront.size ?
            tripBuilder = new ParetoFront.Builder[10];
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
            List<ParetoFront> stationFront = new ArrayList<>(); // ArrayList ou pas ?
            for(ParetoFront.Builder builder : stationBuilder){
                if (builder == null) stationFront.add(ParetoFront.EMPTY);
                else stationFront.add(builder.build());
            }
            return new Profile(timeTable, date, arrStationId, stationFront);
        }

    }


}
