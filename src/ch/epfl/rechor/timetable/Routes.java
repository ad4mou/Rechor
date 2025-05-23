package ch.epfl.rechor.timetable;

import ch.epfl.rechor.journey.Vehicle;


/**
 * represents indexed routes
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public interface Routes extends Indexed {

    /**
     * returns the type of vehicle on this route
     *
     * @param id the index of the route
     * @return the type of vehicle on this route
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    Vehicle vehicle(int id);

    /**
     * returns the name of the route
     *
     * @param id the index of the route
     * @return the name of the route
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    String name(int id);

}
