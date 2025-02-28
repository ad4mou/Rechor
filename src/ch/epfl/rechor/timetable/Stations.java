package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents indexed stations
 */
public interface Stations extends Indexed{


    /**
     * @param id the index of the station.
     * @return the name of the station for the given index
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    public abstract String name(int id);

    /**
     * Returns the longitude, in degrees, of the station for the given index.
     *
     * @param id the index of the station.
     * @return the longitude of the station
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    public abstract double longitude(int id);
    /**
     *
     * @param id the index of the station.
     * @return the latitude of the station
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    public abstract double latitude(int id);

}
