package ch.epfl.rechor.journey;

import java.util.List;

public enum Vehicle {
    TRAM,
    METRO,
    TRAIN,
    BUS,
    FERRY,
    AERIAL_LIFT,
    FUNICULAR;

    public static final List<Vehicle> ALL = List.of(Vehicle.TRAM, Vehicle.METRO, Vehicle.TRAIN, Vehicle.BUS, Vehicle.FERRY, Vehicle.AERIAL_LIFT, Vehicle.FUNICULAR);
}

