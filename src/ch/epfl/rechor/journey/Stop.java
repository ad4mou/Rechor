package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.util.Objects;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * class to represent a Transport Stop of a Journey
 *
 * @param name         the name of the stop
 * @param platformName the name of the platform
 * @param longitude    the longitude of the stop
 * @param latitude     the latitude of the stop
 */
public record Stop(String name, String platformName, double longitude, double latitude) {

    /**
     * Checks that the values of longitude and latitude are coherent and that the name of the stop
     * is valid
     */
    public Stop {
        Preconditions.checkArgument(longitude >= -180 && longitude <= 180);
        Preconditions.checkArgument(latitude >= -90 && latitude <= 90);
        Objects.requireNonNull(name);
    }

}