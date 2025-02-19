package ch.epfl.rechor.journey;

public record Stop(String name, String plateformName, double lg, double lat) {


    public Stop {
        if ((lg >= -180 && lg <= 180 )|| (lat >= -90 && lat<= 90) )
            throw new IllegalArgumentException();
        if (name==null)
            throw new  NullPointerException();
    }}