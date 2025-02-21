package ch.epfl.rechor;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import java.text.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;

/**
 * class to create Icalendar Events
 */
public class IcalBuilder {
    private StringBuilder event;
    private boolean hasEnded;
    private List<Component> components;

    public IcalBuilder(){
        event = new StringBuilder();
        components = new ArrayList<>();
        hasEnded = true;

    }

    public enum Component{
        VCALENDAR, VEVENT;
    }

    public enum Name{
        BEGIN, END, PRODID, VERSION, UID, DTSTAMP, DTSTART, DTEND, SUMMARY, DESCRIPTION;
    }


    public IcalBuilder add(Name name, String value){
        event.append(name);
        event.append(":");
        if (value.length()<=75) {
            event.append(value);
        }
        else {
            event.append(value.substring(0,75));
            int length = value.length();
            for (int i = 1; i <= length/75; i += 1) {
                event.append("\n\r");
                event.append(" ") ;
                event.append(value.substring(i*75, Math.min((i+1)*75,length)));
            }
        }
        return this;

    }

    public IcalBuilder add(Name name, LocalDateTime dateTime){
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendValue(ChronoField.YEAR_OF_ERA,4)
                .appendValue(ChronoField.MONTH_OF_YEAR,2)
                .appendValue(ChronoField.DAY_OF_MONTH,2)
                .appendLiteral("T")
                .appendValue(ChronoField.HOUR_OF_DAY,2)
                .appendValue(ChronoField.MINUTE_OF_HOUR,2)
                .appendValue(ChronoField.SECOND_OF_MINUTE,2)
                .toFormatter();
        event.append(name)
                .append(":")
                .append(formatter.format(dateTime))
                .append("\n\r");
        return this;
    }

    public IcalBuilder begin(Component component){
        hasEnded = false;
        event.append("BEGIN");
        event.append(":");
        event.append(component);
        event.append("\n\r");
        components.add(component);
        return this;
    }

    public IcalBuilder end(){
        if (components.isEmpty()) throw new IllegalArgumentException();

        else if (!hasEnded) {
            hasEnded = true;
            event.append("END");
            event.append(":");
            event.append(components.get(0));
            components.removeFirst();
            event.append("\n\r");
        }
        return this;
    }




    public String build(){
        if (!hasEnded) throw new IllegalArgumentException();
        return event.toString();
    }
}
