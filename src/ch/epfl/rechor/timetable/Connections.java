package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents indexed connections
 */
public interface Connections extends Indexed {

    /**
     * @param id the index of the connection.
     * @return the index of the departure stop.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int depStopId(int id);

    /**
     * @param id the index of the connection.
     * @return the departure time of the given connection
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int depMins(int id);

    /**
     * @param id the index of the connection
     * @return the index of the arrival stop of the connection
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    int arrStopId(int id);

    /**
     * @param id the index of the connection
     * @return the arrival time of the connection
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    int arrMins(int id);

    /**
     * @param id the index of the connection.
     * @return the index of the trip to which the connection belongs
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int tripId(int id);

    /**
     * @param id the index of the connection
     * @return the position of the given connection within its trip.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int tripPos(int id);

    /**
     * @param id the index of the connection.
     * @return the index of the next connection in the trip.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int nextConnectionId(int id);
}
