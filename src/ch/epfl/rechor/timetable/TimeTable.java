package ch.epfl.rechor.timetable;

import java.time.LocalDate;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public interface TimeTable {
    /**
     * Returns the indexed stations in the timetable.
     *
     * @return the Stations indexed at the given time.
     */
    Stations stations();

    /**
     * Returns the indexed alternative names of stations in the timetable.
     *
     * @return the StationAliases for the indexed Stations at the given time
     */
    StationAliases stationAliases();

    /**
     * Returns the indexed platforms in the timetable.
     *
     * @return the Platforms indexed at the given time.
     */
    Platforms platforms();

    /**
     * Returns the indexed routes in the timetable.
     *
     * @return the Routes indexed at the given time.
     */
    Routes routes();

    /**
     * Returns the indexed transfers in the timetable.
     *
     * @return the Transfers indexed at the given time.
     */
    Transfers transfers();

    /**
     * Returns the indexed trips active on the given date.
     *
     * @param date the date for which active trips are requested.
     * @return the Trips instance representing active trips on the given date.
     */
    Trips tripsFor(LocalDate date);

    /**
     * Returns the indexed connections active on the given date.
     *
     * @param date the date for which active connections are requested.
     * @return the Connections instance representing active connections on the given date.
     */
    Connections connectionsFor(LocalDate date);

    /**
     * Returns true if and only if the given stop index corresponds to a station
     * (and not a platform).
     *
     * @param stopId the stop index to check.
     * @return true if the given index is a station index, false otherwise.
     */
    default boolean isStationId(int stopId) {
        return (stopId < stations().size() & stopId >= 0);
    }

    /**
     * Returns true if and only if the given stop index corresponds to a platform
     * (and not a station).
     *
     * @param stopId the stop index to check.
     * @return true if the given index is a platform index, false otherwise.
     */
    default boolean isPlatformId(int stopId) {
        return (stopId >= stations().size() & stopId <= stations().size()+ platforms().size());
    }

    /**
     * Returns the station index of the given stop index.
     * If the stop itself is a station, the same index is returned.
     *
     * @param stopId the stop index.
     * @return the corresponding station index.
     */
    default int stationId(int stopId) {
        if (isStationId(stopId)) {
            return stopId;
        } else {
            return platforms().stationId(stopId); //Platforms.stationId() je crosi faut uilsier  ca mais n peut pas!!!
        }
    }

    /**
     * Returns the platform name for the given stop index, or null if the stop is a station.
     *
     * @param stopId the stop index.
     * @return the platform name if the stop is a platform, or null if it is a station.
     */
    default String platformName(int stopId) {
        if (isPlatformId(stopId)) {
            return platforms().name(stationId(stopId));
        } else {
            return null;
        }
    }
}
