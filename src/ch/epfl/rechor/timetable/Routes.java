package ch.epfl.rechor.timetable;

import ch.epfl.rechor.journey.Vehicle;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public interface Routes extends Indexed {
    /**
     * Returns the type of vehicle serving the route for the given index.
     *
     * @param id the index of the route.
     * @return the type of vehicle serving the route.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    Vehicle vehicle(int id);
    /**
     * Returns the name of the route for the given index.
     *
     * @param id the index of the route.
     * @return the name of the route.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    String name(int id);

}
