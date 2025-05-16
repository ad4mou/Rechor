package ch.epfl.rechor.journey;

import ch.epfl.rechor.IcalBuilder;

import java.time.LocalDateTime;
import java.util.StringJoiner;
import java.util.UUID;

import static ch.epfl.rechor.FormatterFr.formatLeg;
import static ch.epfl.rechor.IcalBuilder.Component.*;
import static ch.epfl.rechor.IcalBuilder.Name.*;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents a converter of a Journey to an Icalendar event
 */
public final class JourneyIcalConverter {

    private JourneyIcalConverter() {
    }

    /**
     * Converts a given Journey object into an iCalendar event string The method generates an
     * iCalendar format (.ics)
     * @param journey The journey object containing the details of the trip
     * @return A string in iCalendar format representing the event
     */
    public static String toIcalendar(Journey journey) {

        StringJoiner legs = new StringJoiner("\\n");
        for (Journey.Leg leg : journey.legs()) {
            switch (leg) {
                case Journey.Leg.Foot f -> legs.add(formatLeg(f));
                case Journey.Leg.Transport t -> legs.add(formatLeg(t));
            }
        }
        return new IcalBuilder()
            .begin(VCALENDAR)
            .add(VERSION, "2.0")
                .add(PRODID, "ReCHor")
            .begin(VEVENT)
            .add(UID, UUID.randomUUID().toString())
            .add(DTSTAMP, LocalDateTime.now())
            .add(DTSTART, journey.depTime())
            .add(DTEND, journey.arrTime())
            .add(SUMMARY, journey.depStop().name() + " → " + journey.arrStop().name())
            .add(IcalBuilder.Name.DESCRIPTION, legs.toString())
            .end()
            .end()
            .build();
    }
}
