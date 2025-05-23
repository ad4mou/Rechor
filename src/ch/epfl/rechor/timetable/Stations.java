package ch.epfl.rechor.timetable;

/**
 * represents indexed stations
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public interface Stations extends Indexed {


    /**
     * returns the name of the station for the given index
     *
     * @param id the index of the station.
     * @return the name of the station for the given index
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    String name(int id);

    /**
     * Returns the longitude, in degrees, of the station for the given index
     *
     * @param id the index of the station
     * @return the longitude of the station
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    double longitude(int id);

    /**
     * returns the latitude of the station
     *
     * @param id the index of the station
     * @return the latitude of the station
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    double latitude(int id);

}
