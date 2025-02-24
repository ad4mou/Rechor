package ch.epfl.rechor.timetable;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public interface StationAliases extends Indexed{
    /**
     * Returns the alternative name for the given index.
     *
     * @param id the index of the alternative name.
     * @return the alternative name corresponding to the given index.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    String alias(int id);
    /**
     * Returns the name of the station corresponding to the given alternative name index.
     *
     * @param id the index of the alternative name.
     * @return the station name corresponding to the alternative name index.
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    String stationName(int id);

}
