package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

/*
 *	Author:      Adam
 */
public final class FormatterFr {

    private FormatterFr() {}

    public static String formatDuration(Duration duration){

        int hours = ((int)duration.getSeconds())/3600;
        int minutes =(((int)duration.getSeconds()) - hours*3600)/60;

        if (hours<1) return minutes+ " min";
        else return hours + " h " + minutes + " min";
    }

    public static String formatTime(LocalDateTime dateTime){
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendValue(ChronoField.HOUR_OF_DAY)
                .appendLiteral('h')
                .appendValue(ChronoField.MINUTE_OF_HOUR,2)
                .toFormatter();

        return fmt.format(dateTime);


    }

    public static String formatPlatformName(Stop stop){
        if (stop.platformName() == null || stop.platformName().equals("")) return "";

        else if (Character.isDigit(stop.platformName().charAt(0))) {
            return "voie "+ stop.platformName();
        }

        else return "quai " + stop.platformName();

    }

    public static String formatLeg(Journey.Leg.Foot footLeg){

        if (footLeg.isTransfer()){
            return "changement (" + formatDuration(footLeg.duration()) + ")";
        }

        else {
            return "trajet à pied (" + formatDuration(footLeg.duration()) + ")" ;
        }





    }

    public static String formatLeg(Journey.Leg.Transport leg){
        StringBuilder fleg = new StringBuilder()
                .append(formatTime(leg.depTime()))
                .append(" ")
                .append(leg.depStop().name());
                if (leg.depStop().platformName() != null) fleg.append(" ("+formatPlatformName(leg.depStop())+")");
                fleg.append(" → ")
                        .append(leg.arrStop().name())
                        .append(" (arr. ")
                        .append(formatTime(leg.arrTime()));
                if (leg.arrStop().platformName() != null) fleg.append(" "+formatPlatformName(leg.arrStop()));
                fleg.append(")");
                return fleg.toString();


    }

    public static String formatRouteDestination(Journey.Leg.Transport transportLeg){
        StringBuilder fleg = new StringBuilder()
                .append(transportLeg.route())
                .append(" Direction ")
                .append(transportLeg.destination());
        return fleg.toString();

    }





}
