package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public interface Connections extends Indexed{
    /**
     * Returns the index of the departure stop for the given connection.
     *
     * @param id the index of the connection.
     * @return the index of the departure stop.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int depStopId(int id);

    /**
     * Returns the departure time of the given connection, expressed in minutes after midnight.
     *
     * @param id the index of the connection.
     * @return the departure time in minutes after midnight.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int depMins(int id);

    /**
     * Returns the index of the arrival stop for the given connection.
     *
     * @param id the index of the connection.
     * @return the index of the arrival stop.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int arrStopId(int id);

    /**
     * Returns the arrival time of the given connection, expressed in minutes after midnight.
     *
     * @param id the index of the connection.
     * @return the arrival time in minutes after midnight.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int arrMins(int id);

    /**
     * Returns the index of the trip to which the given connection belongs.
     *
     * @param id the index of the connection.
     * @return the index of the corresponding trip.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int tripId(int id);

    /**
     * Returns the position of the given connection within its trip.
     * The first connection in a trip has position 0.
     *
     * @param id the index of the connection.
     * @return the position of the connection within the trip.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int tripPos(int id);

    /**
     * Returns the index of the next connection within the same trip.
     * If the given connection is the last in the trip, this method returns
     * the index of the first connection in the trip.
     *
     * @param id the index of the connection.
     * @return the index of the next connection in the trip.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int nextConnectionId(int id);
}
