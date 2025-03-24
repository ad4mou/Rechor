package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * This class contains all the methods to format the data(durations, dates, Destination, etc...)
 */
public final class FormatterFr {

    /**
     * private constructor to make it impossible to instantiate this class
     */
    private FormatterFr() {}

    /**
     * @param duration the duration to format
     * @return the duration in hours and minutes with spaces and units
     */
    public static String formatDuration(Duration duration){

        int hours = ((int)duration.getSeconds())/3600;
        int minutes =(((int)duration.getSeconds()) - hours*3600)/60;

        if (hours<1) return minutes+ " min";
        else return hours + " h " + minutes + " min";
    }

    /**
     * @param dateTime the date to format
     * @return the date with just hours and minutes in format "16h30"
     */
    public static String formatTime(LocalDateTime dateTime){
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendValue(ChronoField.HOUR_OF_DAY)
                .appendLiteral('h')
                .appendValue(ChronoField.MINUTE_OF_HOUR,2)
                .toFormatter();

        return fmt.format(dateTime);


    }

    /**
     * @param stop the Transport station
     * @return the platform name formatted for example "voie 1"
     */
    public static String formatPlatformName(Stop stop){
        if (stop.platformName() == null || stop.platformName().equals("")) return "";

        else if (Character.isDigit(stop.platformName().charAt(0))) {
            return "voie "+ stop.platformName();
        }

        else return "quai " + stop.platformName();

    }



    /**
     * @param footLeg is a walk to take another transport
     * @return the footleg type and duration formatted
     */
    public static String formatLeg(Journey.Leg.Foot footLeg){

        if (footLeg.isTransfer()){
            return "changement (" + formatDuration(footLeg.duration()) + ")";
        }

        else {
            return "trajet à pied (" + formatDuration(footLeg.duration()) + ")" ;
        }





    }

    /**
     * @param leg a transport journey
     * @return for the departure and arrival, time and stop name formatted
     */
    public static String formatLeg(Journey.Leg.Transport leg){
        StringBuilder fleg = new StringBuilder()
                .append(formatTime(leg.depTime()))
                .append(" ")
                .append(leg.depStop().name());
                if ((leg.depStop().platformName() != null) && (!leg.depStop().platformName().isEmpty())){
                    fleg.append(" ("+formatPlatformName(leg.depStop())+")");
                }
                fleg.append(" → ")
                        .append(leg.arrStop().name())
                        .append(" (arr. ")
                        .append(formatTime(leg.arrTime()));
                if ((leg.arrStop().platformName() != null) && (!leg.arrStop().platformName().isEmpty())){
                    fleg.append(" "+formatPlatformName(leg.arrStop()));
                }
                fleg.append(")");
                return fleg.toString();


    }


    /**
     * @param transportLeg a transport journey
     * @return the Destination of the current transport formatted
     */
    public static String formatRouteDestination(Journey.Leg.Transport transportLeg){
        StringBuilder fleg = new StringBuilder()
                .append(transportLeg.route())
                .append(" Direction ")
                .append(transportLeg.destination());
        return fleg.toString();

    }





}
