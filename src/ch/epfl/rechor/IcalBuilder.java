package ch.epfl.rechor;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import java.text.DecimalFormat;
import java.time.LocalDateTime;

/**
 * class to create Icalendar Events
 */
public class IcalBuilder {
    private Component component;
    private String event;

    public IcalBuilder(Component component){
        this.component = component;

    }

    public enum Component{
        VCALENDAR, VEVENT;
    }

    public enum Name{
        BEGIN, END, PRODID, VERSION, UID, DTSTAMP, DTSTART, DTEND, SUMMARY, DESCRIPTION;
    }


    public IcalBuilder add(Name name, String value){
        if (value.length()>75){
            int length = value.length();
            String[] lines = new String[100];
            String foldedValue = value.substring(0,75) + "\n";
            for (int i = 75; i <=length; i+=75){
                lines[i] = " " + value.substring(i, i+75);
                foldedValue += lines[i] + "\n";
            }
            value = foldedValue;
        }
        event += name + value + "\n";
        return this;

    }

    public IcalBuilder add(Name name, LocalDateTime dateTime){
        float year = dateTime.getYear();
        float month = dateTime.getMonthValue();
        float day = dateTime.getDayOfMonth();
        float hour = dateTime.getHour();
        float minute = dateTime.getMinute();
        float second = dateTime.getSecond();
        float value = (year);
        DecimalFormat l = new DecimalFormat("####");
        DecimalFormat d = new DecimalFormat("##");
        float t = Float.valueOf(l.format(year))+Float.valueOf(d.format(month))+Float.valueOf(d.format(day))
                +Float.valueOf(d.format(hour))+Float.valueOf(d.format(minute))+Float.valueOf(d.format(second));


        event += name + t +"\n";




        return this;
    }

    public IcalBuilder begin(Component component){

    }

    public IcalBuilder end(){

    }
    public String build(){

    }
}
