package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public interface Stations extends Indexed{
    /**
     * Returns the name of the station for the given index.
     *
     * @param id the index of the station.
     * @return the name of the station.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    public abstract String name(int id);
    /**
     * Returns the longitude, in degrees, of the station for the given index.
     *
     * @param id the index of the station.
     * @return the longitude of the station.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    public abstract double longitude(int id);
    /**
     * Returns the latitude, in degrees, of the station for the given index.
     *
     * @param id the index of the station.
     * @return the latitude of the station.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    public abstract double latitude(int id);

}
