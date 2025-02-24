package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public interface Platforms extends Indexed{
    /**
     * Returns the name of the platform. The name can be empty.
     *
     * @param id the index of the platform.
     * @return the name of the platform.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    String name(int id);
    /**
     * Returns the index of the station to which the given platform belongs.
     *
     * @param id the index of the platform.
     * @return the index of the station.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    public abstract int stationId(int id);
}
