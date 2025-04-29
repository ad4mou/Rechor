package ch.epfl.rechor.gui;

import ch.epfl.rechor.journey.Vehicle;

import javafx.scene.image.Image;
import java.util.EnumMap;
import java.util.Map;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents the images associated with the Vehicle types
 */
public final class VehicleIcons {
    private static final Map<Vehicle, Image> myMap = new EnumMap<>(Vehicle.class);

    /**
     * a private constructor to prevent instanciation
     */
    private VehicleIcons() {}

    /**
     * @param vehicle a Vehicle
     * @return the image representing this vehicle
     */
    public static Image iconFor(Vehicle vehicle) {
        return myMap.computeIfAbsent(vehicle, v -> new Image(v.name() + ".png"));
    }
}
