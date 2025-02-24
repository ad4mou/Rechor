package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public interface Trips extends Indexed{
    /**
     * Returns the index of the route to which the given trip belongs.
     *
     * @param id the index of the trip.
     * @return the index of the corresponding route.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    int routeId(int id);

    /**
     * Returns the name of the final destination of the given trip.
     *
     * @param id the index of the trip.
     * @return the name of the final destination.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    String destination(int id);

}
