package OtherTests;

import ch.epfl.rechor.journey.JourneyIcalConverter;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;
import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import java.time.format.DateTimeFormatter;
import java.util.List;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AJourneyIcalConverterTest {

    @Test
    void JourneyIcalConverterTestOnNonTrivialInput() {

        Journey.Leg leg1 = new Journey.Leg.Transport(
                new Stop("Ecublens VD, EPFL", null, 1.1, 1.2),
                LocalDateTime.of(2025, 2, 18, 16, 13, 0),
                new Stop("Renens VD, gare", null, 1.1, 1.3),
                LocalDateTime.of(2025, 2, 18, 17, 57, 0),
                List.of(),
                Vehicle.METRO,
                "Gruyères",
                "Gruyères"
        );

        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();
        LocalDateTime time = LocalDateTime.now();
        String expectedIcb = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250218T161300\r\n" +
                "DTEND:20250218T175700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Renens VD, gare\r\n" +
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare \\(arr\\. 17h57\\)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";


        String actualIcb = JourneyIcalConverter.toIcalendar(new Journey(List.of(leg1)));

        Pattern pattern = Pattern.compile(expectedIcb);
        Matcher matcher = pattern.matcher(actualIcb);

        System.out.println(actualIcb);
        System.out.println(expectedIcb);
        boolean matchFound = matcher.find();

        System.out.println(matchFound);

        assertTrue(matchFound);
    }


    @Test
    void JourneyIcalConverterTestOnNonTrivialInput2() {

        Journey.Leg leg1 = new Journey.Leg.Transport(
                new Stop("Ecublens VD, EPFL", null, 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 13, 0),
                new Stop("Renens VD, gare", null, 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 19, 0),
                List.of(),
                Vehicle.METRO,
                "Gruyères",
                "Gruyères"
        );

        Journey.Leg leg2 = new Journey.Leg.Foot(
                new Stop("Renens VD, gare", null, 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 19, 0),
                new Stop("Renens VD", "4", 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 22, 0)
        );

        Journey.Leg leg3 = new Journey.Leg.Transport(
                new Stop("Renens VD", "4", 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 26, 0),
                new Stop("Lausanne", "5", 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 33, 0),
                List.of(),
                Vehicle.TRAIN,
                "Gruyères",
                "Gruyères"
        );

        Journey.Leg leg4 = new Journey.Leg.Foot(
                new Stop("Lausanne", "5", 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 33, 0),
                new Stop("Lausanne", "1", 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 38, 0)
        );

        Journey.Leg leg5 = new Journey.Leg.Transport(
                new Stop("Lausanne", "1", 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 16, 40, 0),
                new Stop("Romont FR", "2", 1.4, 1.8),
                LocalDateTime.of(2025, 2, 18, 17, 13, 0),
                List.of(),
                Vehicle.METRO,
                "Gruyères",
                "Gruyères"
        );

        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();
        LocalDateTime time = LocalDateTime.now();
        String expectedIcb = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250218T161300\r\n";

        expectedIcb +=
                "DTEND:20250218T171300\r\n" + "SUMMARY:Ecublens VD, EPFL → Romont FR\r\n" +
                        "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare \\(arr\\. 16h19\\)\\\\ntrajet \r\n" +
                        " à pied \\(3 min\\)\\\\n16h26 Renens VD \\(voie 4\\) → Lausanne \\(arr\\. 16h33 voie 5\\)\\\\nc\r\n" +
                        " hangement \\(5 min\\)\\\\n16h40 Lausanne \\(voie 1\\) → Romont FR \\(arr\\. 17h13 voie 2\\)\r\n" +
                        "END:VEVENT\r\n" +
                        "END:VCALENDAR\r\n";


        String actualIcb = JourneyIcalConverter.toIcalendar(new Journey(List.of(leg1, leg2, leg3, leg4, leg5)));

        Pattern pattern = Pattern.compile(expectedIcb);
        Matcher matcher = pattern.matcher(actualIcb);

        System.out.println(actualIcb);
        System.out.println(expectedIcb);

        boolean matchFound = matcher.find();

        System.out.println(matchFound);
        assertTrue(matchFound);
    }
}
