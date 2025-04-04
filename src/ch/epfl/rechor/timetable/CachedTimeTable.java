package ch.epfl.rechor.timetable;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import java.time.LocalDate;

public final class CachedTimeTable implements TimeTable{
    private final TimeTable horaire;
    private Connections connections;
    private Trips trips;
    private LocalDate dateTrips;
    private LocalDate dateConnections;


    public CachedTimeTable(TimeTable horaire){
        this.horaire=horaire;

    }

    /**
     * @return the Stations indexed at the given time.
     */
    @Override
    public Stations stations() {
        return horaire.stations();
    }

    /**
     * @return the indexed aliases of stations at the given time
     */
    @Override
    public StationAliases stationAliases() {
        return horaire.stationAliases();
    }

    /**
     * @return the indexed platforms indexed at the given time.
     */
    @Override
    public Platforms platforms() {
        return horaire.platforms();
    }

    /**
     * @param stopId the stop index to check
     * @return true if the given index is a station index, false otherwise.
     */
    @Override
    public boolean isStationId(int stopId) {
        return horaire.isStationId(stopId);
    }

    /**
     * @return the indexed routes  at the given time
     */
    @Override
    public Routes routes() {
        return horaire.routes();
    }

    /**
     * @return the indexed transfers indexed at the given time
     */
    @Override
    public Transfers transfers() {
        return horaire.transfers();
    }

    /**
     * @param date the date for which active trips are requested.
     * @return the active trips on the given date.
     */
    @Override
    public Trips tripsFor(LocalDate date) {
        if (trips == null) {
            dateTrips = date;
            trips = horaire.tripsFor(date);
            return trips;
        }else if (date == dateTrips) {
            return trips;
        }else {
            dateTrips=date;
            trips= horaire.tripsFor(date);
            return trips;
        }
    }

    /**
     * @param date the date for which active connections are requested.
     * @return the active connections on the given date
     */
    @Override
    public Connections connectionsFor(LocalDate date) {
        if (connections == null) {
            dateConnections= date;
            connections= horaire.connectionsFor(date);
            return connections;
        }else if (date == dateConnections) {
            return connections;
        }else {
            dateConnections = date;
            connections = horaire.connectionsFor(date);
            return connections;
        }
    }
}
