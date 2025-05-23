package ch.epfl.rechor.timetable;

/**
 * represents indexed transfers
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public interface Transfers extends Indexed {


    /**
     * returns the index of the departure station for the given transfer
     *
     * @param id the index of the transfer.
     * @return the index of the departure station for the given transfer
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int depStationId(int id);

    /**
     * returns the duration of the transfer.
     *
     * @param id the index of the transfer.
     * @return the duration of the transfer.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int minutes(int id);

    /**
     * returns the packed interval of all changes indexes of which the given station is the
     * destination
     *
     * @param stationId the index of the arrival station.
     * @return the packed interval of all changes indexes of which the given station is the
     * destination
     * @throws IndexOutOfBoundsException if stationId is invalid.
     */
    int arrivingAt(int stationId);

    /**
     * returns the number of minutes between the departure and arrival stations.
     *
     * @param depStationId the index of the departure station.
     * @param arrStationId the index of the arrival station.
     * @return the number of minutes between the departure and arrival stations.
     * @throws IndexOutOfBoundsException        if any of the indexes are invalid.
     * @throws java.util.NoSuchElementException if no change is possible.
     */
    int minutesBetween(int depStationId, int arrStationId);
}
