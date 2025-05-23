package ch.epfl.rechor.timetable;

import java.time.LocalDate;

/**
 * Represents a timetable that caches data to avoid redundant loading
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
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
        this.underlyingTimeTable = underlyingTimeTable;
    }

    /**
     * Returns the Stations indexed at the given time.
     * @return the Stations indexed at the given time.
     */
    @Override
    public Stations stations() {
        return underlyingTimeTable.stations();
    }

    /**
     * Returns the indexed aliases of stations at the given time
     * @return the indexed aliases of stations at the given time
     */
    @Override
    public StationAliases stationAliases() {
        return underlyingTimeTable.stationAliases();
    }

    /**
     * Returns the indexed platforms indexed at the given time.
     * @return the indexed platforms indexed at the given time.
     */
    @Override
    public Platforms platforms() {
        return underlyingTimeTable.platforms();
    }

    /**
     * Returns true if the given index is a station index, false otherwise.
     * @param stopId the stop index to check
     * @return true if the given index is a station index, false otherwise.
     */
    @Override
    public boolean isStationId(int stopId) {
        return underlyingTimeTable.isStationId(stopId);
    }

    /**
     * Returns the indexed routes at the given time
     * @return the indexed routes at the given time
     */
    @Override
    public Routes routes() {
        return underlyingTimeTable.routes();
    }

    /**
     * Returns the indexed transfers indexed at the given time
     * @return the indexed transfers indexed at the given time
     */
    @Override
    public Transfers transfers() {
        return underlyingTimeTable.transfers();
    }

    /**
     * Returns the active trips on the given date.
     * @param newDate the date for which active trips are requested.
     * @return the active trips on the given date.
     */
    @Override
    public Trips tripsFor(LocalDate newDate) {
        if (!newDate.equals(date)){
            this.date= newDate;
            connections= underlyingTimeTable.connectionsFor(date);
            trips = underlyingTimeTable.tripsFor(date);
        }
        return trips;
    }

    /**
     * Returns the active connections on the given date
     * @param newDate the date for which active connections are requested.
     * @return the active connections on the given date
     */
    @Override
    public Connections connectionsFor(LocalDate newDate) {
        if (!newDate.equals(date)){
            this.date= newDate;
            connections= underlyingTimeTable.connectionsFor(date);
            trips = underlyingTimeTable.tripsFor(date);
        }
        return connections;
    }
}
