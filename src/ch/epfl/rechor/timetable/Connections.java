package ch.epfl.rechor.timetable;


/**
 * represents indexed connections
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public interface Connections extends Indexed {

    /**
     * returns the index of the departure stop.
     *
     * @param id the index of the connection.
     * @return the index of the departure stop.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int depStopId(int id);

    /**
     * returns the departure time of the given connection
     *
     * @param id the index of the connection.
     * @return the departure time of the given connection
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int depMins(int id);

    /**
     * returns the index of connection's arrival stop
     *
     * @param id the index of the connection
     * @return the index of connection's arrival stop
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    int arrStopId(int id);

    /**
     * returns the arrival time of the connection
     *
     * @param id the index of the connection
     * @return the arrival time of the connection
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    int arrMins(int id);

    /**
     * returns the index of the trip to which the connection belongs
     *
     * @param id the index of the connection.
     * @return the index of the trip to which the connection belongs
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int tripId(int id);

    /**
     * returns the position of the given connection within its trip.
     *
     * @param id the index of the connection
     * @return the position of the given connection within its trip.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int tripPos(int id);

    /**
     * returns the index of the next connection in the trip.
     *
     * @param id the index of the connection.
     * @return the index of the next connection in the trip.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int nextConnectionId(int id);
}
