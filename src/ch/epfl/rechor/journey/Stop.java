package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

public record Stop(String name, String plateformName, double longitude, double latitude) {


    public Stop {
        Preconditions.checkArgument((longitude >= -180 && longitude <= 180 )|| (latitude >= -90 && latitude<= 90));
        Preconditions.checkArgument(plateformName != null);
        Preconditions.checkArgument(name != null);
    }

}