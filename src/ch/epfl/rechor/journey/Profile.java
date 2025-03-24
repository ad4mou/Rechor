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

/**
 * Represents a profile for journeys on a specific date.
 * @param timeTable     The timetable containing journey information.
 * @param date          The date of the profile.
 * @param arrStationId  The ID of the arrival station.
 * @param stationFront  A list of Pareto fronts representing the best journeys.
 */
public final record Profile (TimeTable timeTable, LocalDate date,int arrStationId, List<ParetoFront> stationFront) {

    /**
     * Constructs a Profile and ensures the station fronts are immuable.
     *
     * @param timeTable     The timetable for journeys.
     * @param date          The relevant date.
     * @param arrStationId  The arrival station ID.
     * @param stationFront  The list of Pareto fronts.
     */
    public Profile{
    stationFront = List.copyOf(stationFront);
    }

    /**
     * Gets the connections available on the profile's date.
     *
     * @return The connections for the specified date.
     */
    public Connections connections(){
        return timeTable.connectionsFor(date);
    }

    /**
     * Gets the trips available on the profile's date.
     *
     * @return The trips for the specified date.
     */
    public Trips trips(){
        return timeTable.tripsFor(date);
    }

    /**
     * Gets the Pareto front for a given station.
     *
     * @param stationId The ID of the station.
     * @return The Pareto front for the station.
     * @throws IllegalArgumentException If the station ID is invalid.
     */
    public ParetoFront forStation(int stationId){
        Preconditions.checkArgument(stationId >= 0 && stationId < stationFront.size());
        return stationFront.get(stationId);
    }

    /**
     * Builder class for constructing Profile instances.
     */
    public final static class Builder{
        private final TimeTable timeTable;
        private final LocalDate date;
        private final int arrStationId;
        private final ParetoFront.Builder[] stationBuilder, tripBuilder;

        /**
         * Constructs a new Builder.
         *
         * @param timeTable     The timetable for journeys.
         * @param date          The relevant date.
         * @param arrStationId  The arrival station ID.
         */
        public Builder(TimeTable timeTable, LocalDate date, int arrStationId){
            this.timeTable = timeTable;
            this.date = date;
            this.arrStationId = arrStationId;
            stationBuilder = new ParetoFront.Builder[timeTable.stations().size()];
            tripBuilder = new ParetoFront.Builder[timeTable.tripsFor(date).size()];
        }

        /**
         * Gets the Pareto front builder for a station.
         *
         * @param stationId The ID of the station.
         * @return The Pareto front builder for the station.
         */
        public ParetoFront.Builder forStation(int stationId){
            return stationBuilder[stationId]; // will throw IndexOutOfBounds if index is invalid
        }

        /**
         * Sets the Pareto front builder for a station.
         *
         * @param stationId The ID of the station.
         * @param builder   The Pareto front builder.
         */
        public void setForStation(int stationId, ParetoFront.Builder builder){
            stationBuilder[stationId] = builder;// will throw IndexOutOfBounds if index is invalid
        }

        /**
         * Gets the Pareto front builder for a trip.
         *
         * @param tripId The ID of the trip.
         * @return The Pareto front builder for the trip.
         */
        public ParetoFront.Builder forTrip(int tripId){
            return tripBuilder[tripId]; // will throw IndexOutOfBounds if index is invalid
        }

        /**
         * Sets the Pareto front builder for a trip.
         *
         * @param tripId  The ID of the trip.
         * @param builder The Pareto front builder.
         */
        public void setForTrip(int tripId, ParetoFront.Builder builder){
            tripBuilder[tripId] = builder;// will throw IndexOutOfBounds if index is invalid
        }

        /**
         * Builds a Profile instance from the collected station and trip data.
         *
         * @return A new Profile instance.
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
