package ch.epfl.rechor.journey;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.IcalBuilder;

import java.time.LocalDateTime;
import java.util.StringJoiner;
import java.util.UUID;

public class JourneyIcalConverter {

    private JourneyIcalConverter(){}

    public static String id;

    /**
     * Converts a given Journey object into an iCalendar event string.
     * The method generates an iCalendar format (.ics).
     * @param journey The journey object containing the details of the trip.
     * @return A string in iCalendar format representing the event.
     */
    public static String toIcalendar(Journey journey){
        IcalBuilder trip = new IcalBuilder();
        trip.begin(IcalBuilder.Component.VCALENDAR);
        trip.add(IcalBuilder.Name.VERSION, "2.0");
        trip.add(IcalBuilder.Name.PRODID, "ReCHor");
        trip.begin(IcalBuilder.Component.VEVENT);
        //Faut trouver comment tester sans avoir a faire ca
        id = UUID.randomUUID().toString();
        trip.add(IcalBuilder.Name.UID, id);
        trip.add(IcalBuilder.Name.DTSTAMP, LocalDateTime.now());
        trip.add(IcalBuilder.Name.DTSTART, journey.depTime());
        trip.add(IcalBuilder.Name.DTEND, journey.arrTime());
        trip.add(IcalBuilder.Name.SUMMARY, journey.depStop().name() + " → " + journey.arrStop().name() );

        StringJoiner legs = new StringJoiner("\\n");
        for (Journey.Leg leg : journey.legs()){
            switch (leg) {
                case Journey.Leg.Foot f ->
                        legs.add(FormatterFr.formatLeg((Journey.Leg.Foot) leg));
                case Journey.Leg.Transport t ->
                        legs.add(FormatterFr.formatLeg((Journey.Leg.Transport) leg));
            }
        }



        trip.add(IcalBuilder.Name.DESCRIPTION, legs.toString());
        trip.end();
        trip.end();


        return trip.build();




    }


}
