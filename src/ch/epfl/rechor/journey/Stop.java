package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.util.Objects;

public record Stop(String name, String platformName, double longitude, double latitude) {

    public Stop {
        Preconditions.checkArgument((longitude >= -180 && longitude <= 180 ) );
        Preconditions.checkArgument((latitude >= -90 && latitude <= 90 ) );
        Objects.requireNonNull(name);
    }

}