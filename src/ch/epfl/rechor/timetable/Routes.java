package ch.epfl.rechor.timetable;

import ch.epfl.rechor.journey.Vehicle;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents indexed routes
 */
public interface Routes extends Indexed {

    /**
     * @param id the index of the route.
     * @return the type of vehicle on this route
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    Vehicle vehicle(int id);

    /**
     * @param id the index of the route.
     * @return the name of the route.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    String name(int id);

}
