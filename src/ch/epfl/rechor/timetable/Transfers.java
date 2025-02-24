package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public interface Transfers extends Indexed {
    /**
     * Returns the index of the departure station for the given transfer.
     *
     * @param id the index of the transfer.
     * @return the index of the departure station.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int depStationId(int id);

    /**
     * Returns the number of minutes of the transfer for the given transfer index.
     *
     * @param id the index of the transfer.
     * @return the number of minutes of the transfer.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int minutes(int id);
    /**
     * Returns the index of the station where the transfer arrives for the given departure station
     * using teh packed version of teh interval.
     *
     * @param stationId the index of the departure station.
     * @return the index of the arrival station.
     * @throws IndexOutOfBoundsException if stationId is invalid.
     */
    int arrivingAt(int stationId);

    /**
     * Returns the number of minutes between the departure and arrival stations for a given transfer.
     *
     * @param depStationId the index of the departure station.
     * @param arrStationId the index of the arrival station.
     * @return the number of minutes between the departure and arrival stations.
     * @throws IndexOutOfBoundsException if any of the station indices are invalid.
     * @throws java.util.NoSuchElementException if o change is possible.
     */
    int minutesBetween(int depStationId, int arrStationId);
}
