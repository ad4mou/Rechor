package ch.epfl.rechor.gui;

import ch.epfl.rechor.journey.Vehicle;

import javafx.scene.image.Image;
import java.util.EnumMap;
import java.util.Map;

/**
 * represents the images associated with the Vehicle types
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class VehicleIcons {
    private static final Map<Vehicle, Image> map = new EnumMap<>(Vehicle.class);

    /**
     * a private constructor to prevent instanciation
     */
    private VehicleIcons() {}

    /**
     * Returns the image representing this vehicle
     * @param vehicle a Vehicle
     * @return the image representing this vehicle
     */
    public static Image iconFor(Vehicle vehicle) {
        return map.computeIfAbsent(vehicle, v -> new Image(v.name() + ".png"));
    }
}
