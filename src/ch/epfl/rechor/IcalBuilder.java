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
    private List<Component> components;

    /**
     * Constructor for IcalBuilder
     */
    public IcalBuilder(){
        event = new StringBuilder();
        components = new ArrayList<>();
    }

    /**
     * the two types of components
     */
    public enum Component{
        VCALENDAR, VEVENT;
    }

    /**
     * all the possible attributes to be added to events
     */
    public enum Name{
        BEGIN, END, PRODID, VERSION, UID, DTSTAMP, DTSTART, DTEND, SUMMARY, DESCRIPTION;
    }


    /**
     * adds an attribute to the event with a string
     * @param name the name of the attribute
     * @param value the string of the attribute which is folded if its length exceeds 75 characters
     * @return the event with this attribute added to it
     */
    public IcalBuilder add(Name name, String value){
        value = name + ":" + value;
        int length = value.length();
        int maxFirstLineLength = 75;
        int maxContinuationLength = 74;
        if (length<=maxFirstLineLength) {
            event.append(value);
            event.append("\r\n");
        }
        else {
            event.append(value.substring(0,maxFirstLineLength));
            event.append("\r\n");
            for (int i = maxFirstLineLength; i < length; i += maxContinuationLength) {
                event.append(" ") ;
                event.append(value.substring(i, Math.min(i+maxContinuationLength, length)));
                event.append("\r\n");
            }
        }
        return this;

    }

    /**
     * adds an attribute to the event with a date
     * @param name the name of the attribute
     * @param dateTime the date of that attribute
     * @return the event with this attribute added to it
     */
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
                .append("\r\n");
        return this;
    }

    /**
     * Begins a component of the event
     * @param component the component, can be VEVENT or VCALENDAR
     * @return the event with the component started
     */
    public IcalBuilder begin(Component component){
        event.append("BEGIN");
        event.append(":");
        event.append(component);
        event.append("\r\n");
        components.add(component);
        return this;
    }

    /**
     * ends the last component to have been started
     * @return the event with the last component ended
     */
    public IcalBuilder end(){
        if (components.isEmpty()) throw new IllegalArgumentException();
        event.append("END");
        event.append(":");
        event.append(components.getLast());
        components.removeLast();
        event.append("\r\n");

        return this;
    }


    /**
     * builds the event
     * @return the event as a string in iCalendar format
     */
    public String build(){
        if (!components.isEmpty()) throw new IllegalArgumentException();
        return event.toString();
    }
}
