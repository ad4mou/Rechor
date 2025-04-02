package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents indexed trips using Transports
 */
public interface Trips extends Indexed {

    /**
     * @param id the index of the trip.
     * @return the index of the corresponding route
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    int routeId(int id);

    /**
     * @param id the index of the trip.
     * @return the name of the final destination for the given trip
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    String destination(int id);

}
