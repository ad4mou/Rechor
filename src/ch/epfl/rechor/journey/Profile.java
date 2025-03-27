package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * Represents a profile for journeys going to a certain station on a specific date.
 * @param timeTable     The timetable containing all the data
 * @param date          The date of the profile.
 * @param arrStationId  The ID of the arrival station.
 * @param stationFront  A list of Pareto fronts for each station to know the most optimal journeys
 */
public record Profile (TimeTable timeTable, LocalDate date,int arrStationId, List<ParetoFront> stationFront) {

    /**
     * Constructs a Profile and ensures the station fronts are immutable
     */
    public Profile{
    stationFront = List.copyOf(stationFront);
    }

    /**
     * @return all the possible connections for the specified date
     */
    public Connections connections(){
        return timeTable.connectionsFor(date);
    }

    /**
     * @return all the possible trips for the specified date
     */
    public Trips trips(){
        return timeTable.tripsFor(date);
    }

    /**
     * @param stationId The ID of the station.
     * @return the Pareto front of the given station.
     * @throws IllegalArgumentException If the station ID is invalid.
     */
    public ParetoFront forStation(int stationId){
        Preconditions.checkArgument(stationId >= 0 && stationId < stationFront.size());
        return stationFront.get(stationId);
    }

    /**
     * Builder class for constructing Profile instances
     */
    public final static class Builder{
        private final TimeTable timeTable;
        private final LocalDate date;
        private final int arrStationId;
        private final ParetoFront.Builder[] stationBuilder, tripBuilder;

        /**
         * Constructs a new Builder
         * @param timeTable     The timetable containing all the data
         * @param date          The date
         * @param arrStationId  The arrival station ID
         */
        public Builder(TimeTable timeTable, LocalDate date, int arrStationId){
            this.timeTable = timeTable;
            this.date = date;
            this.arrStationId = arrStationId;
            stationBuilder = new ParetoFront.Builder[timeTable.stations().size()];
            tripBuilder = new ParetoFront.Builder[timeTable.tripsFor(date).size()];
        }

        /**
         * @param stationId The id of the station
         * @return The Pareto front builder of the station
         * @throws IndexOutOfBoundsException  if the station id is invalid
         */
        public ParetoFront.Builder forStation(int stationId){
            return stationBuilder[stationId];
        }

        /**
         * Sets the Pareto front builder for a station
         * @param stationId The ID of the station
         * @param builder   The Pareto front builder
         * @throws IndexOutOfBoundsException if the station id is invalid
         */
        public void setForStation(int stationId, ParetoFront.Builder builder){
            stationBuilder[stationId] = builder;
        }

        /**
         * @param tripId The ID of the trip
         * @return The Pareto front builder of the given trip
         * @throws IndexOutOfBoundsException if the trip id is invalid
         */
        public ParetoFront.Builder forTrip(int tripId){
            return tripBuilder[tripId];
        }

        /**
         * Sets the Pareto front builder for a given trip
         * @param tripId  The ID of the trip
         * @param builder The Pareto front builder
         * @throws IndexOutOfBoundsException if the trip id is invalid
         */
        public void setForTrip(int tripId, ParetoFront.Builder builder){
            tripBuilder[tripId] = builder;
        }

        /**
         * Builds a Profile instance from the collected station and trip data
         * @return the Profile built
         */
        public Profile build(){
            ArrayList<ParetoFront> stationFront = new ArrayList<>();
            for(int i =0; i< timeTable.stations().size(); i++){
                if (stationBuilder[i] == null) stationFront.add(ParetoFront.EMPTY) ;
                else stationFront.add(stationBuilder[i].build());
            }
            return new Profile(timeTable, date, arrStationId, stationFront);
        }
    }


}
