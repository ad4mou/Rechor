package ch.epfl.rechor.timetable;

import java.time.LocalDate;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents public transport at a given time
 */
public interface TimeTable {

    /**
     * return the Stations indexed at the given time.
     * @return the Stations indexed at the given time.
     */
    Stations stations();

    /**
     * @return the indexed aliases of stations at the given time
     */
    StationAliases stationAliases();

    /**
     * @return the indexed platforms indexed at the given time.
     */
    Platforms platforms();

    /**
     * @return the indexed routes  at the given time
     */
    Routes routes();

    /**
     * @return the indexed transfers indexed at the given time
     */
    Transfers transfers();

    /**
     * @param date the date for which active trips are requested.
     * @return the active trips on the given date.
     */
    Trips tripsFor(LocalDate date);

    /**
     * @param date the date for which active connections are requested.
     * @return the active connections on the given date
     */
    Connections connectionsFor(LocalDate date);

    /**
     * @param stopId the stop index to check
     * @return true if the given index is a station index, false otherwise.
     */
    default boolean isStationId(int stopId) {
        return ((stopId < stations().size()) && (stopId >= 0));
    }

    /**
     * @param stopId the stop index to check
     * @return true if the given index is a platform index, false otherwise.
     */
    default boolean isPlatformId(int stopId) {
        return ((stopId >= stations().size())) &&
                ((stopId < stations().size() + platforms().size()));
    }

    /**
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
