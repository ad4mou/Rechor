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
    private LocalDate date;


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
     * @param d the date for which active trips are requested.
     * @return the active trips on the given date.
     */
    @Override
    public Trips tripsFor(LocalDate d) {
        if (trips == null) {
            date = d;
            trips = horaire.tripsFor(date);
            return trips;
        }else if (date.equals(d)) {
            return trips;
        }else {
            date = d;
            trips= horaire.tripsFor(date);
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
            connections= horaire.connectionsFor(date);
            return connections;
        }
        else if (date.equals(d)) {
            return connections;
        }

        else {
            date = d;
            connections = horaire.connectionsFor(date);
            return connections;
        }
    }
}
