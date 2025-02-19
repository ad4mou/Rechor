package ch.epfl.rechor.journey;

import java.util.List;

public enum Vehicule {
    TRAM,
    METRO,
    TRAIN,
    BUS,
    FERRY,
    AERIAL_LIFT,
    FUNICULAR;

    public static final List<Vehicule> ALL = List.of(Vehicule.TRAM, Vehicule.METRO, Vehicule.TRAIN, Vehicule.BUS, Vehicule.FERRY, Vehicule.AERIAL_LIFT, Vehicule.FUNICULAR);
}

