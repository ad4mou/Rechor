package ch.epfl.rechor.timetable;

/**
 * represents indexed station aliases
 *
 * @author: Adam Damou (391907)
 * @author: Sacha Barnave-Gaffney (391280)
 */
public interface StationAliases extends Indexed {

    /**
     * @param id the index of the alias.
     * @return the alias corresponding to the given index.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    String alias(int id);

    /**
     * @param id the index of the alias.
     * @return the station name corresponding to the alias.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    String stationName(int id);

}
