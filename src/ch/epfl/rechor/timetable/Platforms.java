package ch.epfl.rechor.timetable;


/**
 * represents indexed platforms
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public interface Platforms extends Indexed {

    /**
     * returns the name of the platform
     *
     * @param id the index of the platform
     * @return the name of the platform
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    String name(int id);

    /**
     * returns the index of the station to which the platform belongs
     *
     * @param id the index of the platform
     * @return the index of the station to which the platform belongs
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    int stationId(int id);
}
