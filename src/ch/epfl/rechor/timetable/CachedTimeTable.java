package ch.epfl.rechor.timetable;

import java.time.LocalDate;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */



/**
 * Represents a timetable that caches data to avoid redundant loading
 */
public final class CachedTimeTable implements TimeTable{
    private final TimeTable underlyingTimeTable;
    private Connections connections;
    private Trips trips;
    private LocalDate date;

    /**
     * Constructor of a CachedTimeTable
     * @param underlyingTimeTable the underlying timetable to cache data from
     */
    public CachedTimeTable(TimeTable underlyingTimeTable){
        this.underlyingTimeTable=underlyingTimeTable;
    }

    /**
     * @return the Stations indexed at the given time.
     */
    @Override
    public Stations stations() {
        return underlyingTimeTable.stations();
    }

    /**
     * @return the indexed aliases of stations at the given time
     */
    @Override
    public StationAliases stationAliases() {
        return underlyingTimeTable.stationAliases();
    }

    /**
     * @return the indexed platforms indexed at the given time.
     */
    @Override
    public Platforms platforms() {
        return underlyingTimeTable.platforms();
    }

    /**
     * @param stopId the stop index to check
     * @return true if the given index is a station index, false otherwise.
     */
    @Override
    public boolean isStationId(int stopId) {
        return underlyingTimeTable.isStationId(stopId);
    }

    /**
     * @return the indexed routes  at the given time
     */
    @Override
    public Routes routes() {
        return underlyingTimeTable.routes();
    }

    /**
     * @return the indexed transfers indexed at the given time
     */
    @Override
    public Transfers transfers() {
        return underlyingTimeTable.transfers();
    }

    /**
     * @param d the date for which active trips are requested.
     * @return the active trips on the given date.
     */
    @Override
    public Trips tripsFor(LocalDate d) {
        if (trips == null) {
            date = d;
            trips = underlyingTimeTable.tripsFor(date);
            return trips;
        }else if (date.equals(d)) {
            return trips;
        }else {
            date = d;
            trips= underlyingTimeTable.tripsFor(date);
            return trips;
        }
    }

    /**
     * @param d the date for which active connections are requested.
     * @return the active connections on the given date
     */
    @Override
    public Connections connectionsFor(LocalDate d) {
        if (connections == null) {
            this.date= d;
            connections= underlyingTimeTable.connectionsFor(date);
            return connections;
        }
        else if (date.equals(d)) {
            return connections;
        }

        else {
            date = d;
            connections = underlyingTimeTable.connectionsFor(date);
            return connections;
        }
    }
}
