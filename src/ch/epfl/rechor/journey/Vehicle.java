package ch.epfl.rechor.journey;

import java.util.List;


/**
 * Class to represent a Vehicle(a means of Transport)
 *
 * @author: Adam Damou (391907)
 * @author: Sacha Barnave-Gaffney (391280)
 */
public enum Vehicle {
    TRAM,
    METRO,
    TRAIN,
    BUS,
    FERRY,
    AERIAL_LIFT,
    FUNICULAR;

    public static final List<Vehicle> ALL = List.of(Vehicle.values());
}
