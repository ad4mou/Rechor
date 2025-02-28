package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents indexed platforms
 */
public interface Platforms extends Indexed{

    /**
     * @param id the index of the platform.
     * @return the name of the platform.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    String name(int id);

    /**
     * @param id the index of the platform.
     * @return the index of the station to which the platform belongs
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    public abstract int stationId(int id);
}
