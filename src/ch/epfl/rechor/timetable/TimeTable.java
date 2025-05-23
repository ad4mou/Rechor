package ch.epfl.rechor.timetable;

import java.time.LocalDate;

/**
 * represents public transport at a given time
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public interface TimeTable {

    /**
     * returns the Stations indexed at the given time.
     *
     * @return the Stations indexed at the given time.
     */
    Stations stations();

    /**
     * returns the indexed aliases of stations at the given time
     *
     * @return the indexed aliases of stations at the given time
     */
    StationAliases stationAliases();

    /**
     * returns the indexed platforms indexed at the given time.
     *
     * @return the indexed platforms indexed at the given time.
     */
    Platforms platforms();

    /**
     * returns the indexed routes at the given time
     *
     * @return the indexed routes at the given time
     */
    Routes routes();

    /**
     * returns the indexed transfers indexed at the given time
     *
     * @return the indexed transfers indexed at the given time
     */
    Transfers transfers();

    /**
     * returns the active trips on the given date.
     *
     * @param date the date for which active trips are requested.
     * @return the active trips on the given date.
     */
    Trips tripsFor(LocalDate date);

    /**
     * returns the active connections on the given date
     *
     * @param date the date for which active connections are requested.
     * @return the active connections on the given date
     */
    Connections connectionsFor(LocalDate date);

    /**
     * returns true if the given index is a station index, false otherwise.
     *
     * @param stopId the stop index to check
     * @return true if the given index is a station index, false otherwise.
     */
    default boolean isStationId(int stopId) {
        return ((stopId < stations().size()) && (stopId >= 0));
    }

    /**
     * returns true if the given index is a platform index, false otherwise.
     *
     * @param stopId the stop index to check
     * @return true if the given index is a platform index, false otherwise.
     */
    default boolean isPlatformId(int stopId) {
        return ((stopId >= stations().size())) &&
                ((stopId < stations().size() + platforms().size()));
    }

    /**
     * returns the corresponding station index
     *
     * @param stopId the stop index
     * @return the corresponding station index
     */
    default int stationId(int stopId) {
        if (isStationId(stopId)) {
            return stopId;
        } else {
            return platforms().stationId(stopId - stations().size());
        }
    }

    /**
     * returns the platform name if the stop is a platform, or null if it is a station
     *
     * @param stopId the stop index
     * @return the platform name if the stop is a platform, or null if it is a station
     */
    default String platformName(int stopId) {
        if (isPlatformId(stopId)) {
            return platforms().name(stopId - stations().size());
        } else {
            return null;
        }
    }

}
