package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents indexed transfers
 */
public interface Transfers extends Indexed {


    /**
     * @param id the index of the transfer.
     * @return the index of the departure station for the given transfer
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int depStationId(int id);

    /**
     * @param id the index of the transfer.
     * @return the number of minutes of the transfer.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int minutes(int id);

    /**
     * @param stationId the index of the arrival station.
     * @return the packed interval of all changes indexes of which the given station is the
     * destination
     * @throws IndexOutOfBoundsException if stationId is invalid.
     */
    int arrivingAt(int stationId);

    /**
     * @param depStationId the index of the departure station.
     * @param arrStationId the index of the arrival station.
     * @return the number of minutes between the departure and arrival stations.
     * @throws IndexOutOfBoundsException        if any of the indexes are invalid.
     * @throws java.util.NoSuchElementException if no change is possible.
     */
    int minutesBetween(int depStationId, int arrStationId);
}
