package ch.epfl.rechor.journey;

import ch.epfl.rechor.IcalBuilder;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MyJourneyIcalConverterTest {

    @Test
    void toIcalendarWorks() {

        List<Journey.Leg> legs = new ArrayList<>();

        legs.add(new Journey.Leg.Transport(
                new Stop("Ecublens VD, EPFL","", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 16, 13, 0),
                new Stop("Renens VD, gare", "", 7, 47),
                LocalDateTime.of(2025, 02, 18, 16, 19, 0),
                null , Vehicle.METRO, "m1", "Renens VD, gare" ));


        legs.add( new Journey.Leg.Foot(
                new Stop("Renens VD, gare","", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 16, 19, 0),
                new Stop("Renens VD", "voie 4", 7, 47),
                LocalDateTime.of(2025, 02, 18, 16, 22, 0)));


        legs.add( new Journey.Leg.Transport(
                new Stop("Renens VD","voie 4", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 16, 26, 0),
                new Stop("Lausanne", "voie 5", 7, 47),
                LocalDateTime.of(2025, 02, 18, 16, 33, 0),
                null, Vehicle.TRAIN, "R4", "Bex"));

        legs.add( new Journey.Leg.Foot(
                new Stop("Lausanne","voie 5", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 16, 33, 0),
                new Stop("Lausanne", "voie 1", 7, 47),
                LocalDateTime.of(2025, 02, 18, 16, 38, 0)));

        legs.add( new Journey.Leg.Transport(
                new Stop("Lausanne","voie 1", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 16, 40, 0),
                new Stop("Romont FR", "voie 2", 7, 47),
                LocalDateTime.of(2025, 02, 18, 17, 13, 0),
                null, Vehicle.TRAIN, "IR15", "Lucerne"));

        legs.add( new Journey.Leg.Foot(
                new Stop("Romont FR","voie 2", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 17, 13, 0),
                new Stop("Romont FR", "voie 1", 7, 47),
                LocalDateTime.of(2025, 02, 18, 17, 16, 0)));

        legs.add( new Journey.Leg.Transport(
                new Stop("Romont FR","voie 1", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 17, 22, 0),
                new Stop("Bulle", "voie 2", 7, 47),
                LocalDateTime.of(2025, 02, 18, 17, 41, 0),
                null, Vehicle.TRAIN, "RE2", "Broc-Chocolaterie"));

        legs.add( new Journey.Leg.Foot(
                new Stop("Bulle","voie 2", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 17, 41, 0),
                new Stop("Bulle", "voie 4", 7, 47),
                LocalDateTime.of(2025, 02, 18, 17, 44, 0)));



        legs.add( new Journey.Leg.Transport(
                new Stop("Bulle","voie 4", 7, 47 ),
                LocalDateTime.of(2025, 02,18, 17, 50, 0),
                new Stop("Gruyères", "voie 2", 7, 47),
                LocalDateTime.of(2025, 02, 18, 17, 57, 0),
                null, Vehicle.TRAIN, "RE3", "Broc-Chocolaterie"));

        String actual = JourneyIcalConverter.toIcalendar(new Journey(legs));

        IcalBuilder a = new IcalBuilder();
        a.add(IcalBuilder.Name.DTSTAMP, LocalDateTime.now());
        String expected =
                "BEGIN:VCALENDAR\r\n"
                        + "VERSION:2.0\r\n"
                        + "PRODID:ReCHor\r\n"
                        + "BEGIN:VEVENT\r\n"
                        + "UID:"+ JourneyIcalConverter.id +    "\r\n"
                        + a.build()
                        + "DTSTART:20250218T161300\r\n"
                        + "DTEND:20250218T175700\r\n"
                        + "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n"
                        + "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet \r\n"
                        + " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc\r\n"
                        + " hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\r\n"
                        + " \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\r\n"
                        + " \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n"
                        +  "END:VEVENT\r\n"
                        + "END:VCALENDAR\r\n";

        assertEquals(expected, actual );




    }
}