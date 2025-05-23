package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;


/**
 * This class contains all the methods to format the data(durations, dates, Destination, etc...)
 *
 * @author: Adam Damou (391907)
 * @author: Sacha Barnave-Gaffney (391280)
 */
public final class FormatterFr {
    private static final DateTimeFormatter fmt = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.HOUR_OF_DAY)
            .appendLiteral('h')
            .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
            .toFormatter();

    /**
     * private constructor to make it impossible to instantiate this class
     */
    private FormatterFr() {}

    /**
     * returns the duration in hours and minutes with spaces and units
     *
     * @param duration the duration to format
     * @return the duration in hours and minutes with spaces and units
     */
    public static String formatDuration(Duration duration) {

        int hours = ((int) duration.getSeconds()) / 3600;
        int minutes = (((int) duration.getSeconds()) - hours * 3600) / 60;

        if (hours < 1) return minutes + " min";
        else return hours + " h " + minutes + " min";
    }

    /**
     * returns the date with just hours and minutes in format "16h30"
     *
     * @param dateTime the date to format
     * @return the date with just hours and minutes in format "16h30"
     */
    public static String formatTime(LocalDateTime dateTime) {
        return fmt.format(dateTime);
    }

    /**
     * returns the platform name formatted for example "voie 1"
     *
     * @param stop the Transport station
     * @return the platform name formatted for example "voie 1"
     */
    public static String formatPlatformName(Stop stop) {
        if (stop.platformName() == null || stop.platformName().isEmpty()) return "";

        else if (Character.isDigit(stop.platformName().charAt(0))) {
            return "voie " + stop.platformName();
        } else return "quai " + stop.platformName();
    }

    /**
     * returns the Foot Leg type and duration formatted
     *
     * @param footLeg is a walk to take another transport
     * @return the Foot Leg type and duration formatted
     */
    public static String formatLeg(Journey.Leg.Foot footLeg) {

        if (footLeg.isTransfer()) {
            return "changement (" + formatDuration(footLeg.duration()) + ")";
        } else {
            return "trajet à pied (" + formatDuration(footLeg.duration()) + ")";
        }
    }

    /**
     * returns the time and stop name of the departure and arrival stops, formatted.
     *
     * @param leg a transport journey
     * @return for the departure and arrival, time and stop name formatted
     */
    public static String formatLeg(Journey.Leg.Transport leg) {
        StringBuilder fleg = new StringBuilder()
                .append(formatTime(leg.depTime()))
                .append(" ")
                .append(leg.depStop().name());
        if ((leg.depStop().platformName() != null) && (!leg.depStop().platformName().isEmpty())) {
            fleg.append(" (")
                    .append(formatPlatformName(leg.depStop()))
                    .append(")");
        }
        fleg.append(" → ")
                .append(leg.arrStop().name())
                .append(" (arr. ")
                .append(formatTime(leg.arrTime()));
        if ((leg.arrStop().platformName() != null) && (!leg.arrStop().platformName().isEmpty())) {
            fleg.append(" ")
                    .append(formatPlatformName(leg.arrStop()));
        }
        fleg.append(")");
        return fleg.toString();
    }

    /**
     * returns the Destination of the current transport formatted
     *
     * @param transportLeg a transport journey
     * @return the Destination of the current transport formatted
     */
    public static String formatRouteDestination(Journey.Leg.Transport transportLeg) {
        return transportLeg.route() +
                " Direction " +
                transportLeg.destination();
    }
}
