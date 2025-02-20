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

    String formatDuration(Duration duration){

        int hours = ((int)duration.getSeconds())/3600;
        int minutes =(((int)duration.getSeconds()) - hours*3600)/60;

        if (hours<1) return minutes+ " min";
        else return hours+ " h " + minutes + " min";
    }

    String formatTime(LocalDateTime dateTime){
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendValue(ChronoField.HOUR_OF_DAY)
                .appendLiteral('h')
                .appendValue(ChronoField.MINUTE_OF_DAY)
                .toFormatter();

        return fmt.format(dateTime);


    }

    String formatPlatformName(Stop stop){
        if (stop.platformName() == null || stop.platformName().equals("")) return "";

        else if (Character.isDigit(stop.platformName().charAt(0))) {
            return "voie "+ stop.platformName();
        }

        else return "quai " + stop.platformName();

    }

    String formatLeg(Journey.Leg.Foot footLeg){

        if (footLeg.isTransfer()){
            return "changement (" + formatDuration(footLeg.duration()) + ")";
        }

        else {
            return "trajet à pied (" + formatDuration(footLeg.duration()) + ")" ;
        }





    }

    String formatLeg(Journey.Leg.Transport leg){

    }

    String formatRouteDestination(Journey.Leg.Transport transportLeg){

    }





}
