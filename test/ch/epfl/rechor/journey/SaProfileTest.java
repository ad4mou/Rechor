package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SaProfileTest {
    Profile readProfile(TimeTable timeTable, LocalDate date,int arrStationId) throws IOException {
        Path path =
                Path.of("timetable/profile_" + date + "_" + arrStationId + ".txt");
        try (BufferedReader r = Files.newBufferedReader(path)) {
            Profile.Builder profileB =
                    new Profile.Builder(timeTable, date, arrStationId);
            int stationId = -1;
            String line;
            while ((line = r.readLine()) != null) {
                stationId += 1;
                if (line.isEmpty()) continue;
                ParetoFront.Builder frontB = new ParetoFront.Builder();
                for (String t : line.split(","))
                    frontB.add(Long.parseLong(t, 16));
                profileB.setForStation(stationId, frontB);
            }
            return profileB.build();
        }
    }

    @Test
    public void test() throws IOException {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p, 7872);
        StringBuilder j = new StringBuilder();
        for (int i = 0; i < js.size(); i++) {
            j.append(JourneyIcalConverter.toIcalendar(js.get(i)));
        }
        assertEquals(test2(), deleteRemove(j.toString()));
        String[] parts = JourneyIcalConverter.toIcalendar(js.get(32)).split("\n");
        String[] parts2 = (("BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:bbff399f-d276-4052-8798-9c2f227353de\r\n" +
                "DTSTAMP:20250325T125024\r\n" +
                "DTSTART:20250318T161300\r\n" +
                "DTEND:20250318T175700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet \r\n" +
                " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc\r\n" +
                " hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\r\n" +
                " \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\r\n" +
                " \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n").split("\n"));
        StringBuilder builder1 = new StringBuilder();
        StringBuilder builder2 = new StringBuilder();
        builder1.append(parts[0]).append("\n")
                .append(parts[1]).append("\n")
                .append(parts[2]).append("\n")
                .append(parts[3]).append("\n");
        builder2.append(parts[0]).append("\n")
                .append(parts[1]).append("\n")
                .append(parts[2]).append("\n")
                .append(parts[3]).append("\n");
        for (int i = 6; i < parts.length; i++) {
            builder1.append(parts[i]).append("\n");
            builder2.append(parts2[i]).append("\n");
        }
        assertEquals(builder2.toString(), builder1.toString());
    }

    public static String test2() throws IOException {
        return deleteRemove("BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:8c43cd27-9a47-4297-b68a-cc4379f1f8bc\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T053300\r\n" +
                "DTEND:20250318T072800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:5h33 Ecublens VD, EPFL → Renens VD, gare (arr. 5h39)\\ntrajet à \r\n" +
                " pied (3 min)\\n5h50 Renens VD (voie 5) → Palézieux (arr. 6h16 voie 3)\\nchan\r\n" +
                " gement (3 min)\\n6h19 Palézieux (voie 12) → Gruyères (arr. 7h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:ff5a802d-9eda-44e1-ab8d-796d47158d34\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T055300\r\n" +
                "DTEND:20250318T075700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:5h53 Ecublens VD, EPFL → Renens VD, gare (arr. 5h59)\\ntrajet à \r\n" +
                " pied (3 min)\\n6h08 Renens VD (voie 5) → Lausanne (arr. 6h14 voie 1)\\nchang\r\n" +
                " ement (5 min)\\n6h21 Lausanne (voie 70) → Palézieux (arr. 6h40 voie 2)\\ncha\r\n" +
                " ngement (3 min)\\n6h49 Palézieux (voie 12) → Gruyères (arr. 7h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:2c02d1b1-d49d-40b9-9731-c32b36da38dd\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T061300\r\n" +
                "DTEND:20250318T075700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:6h13 Ecublens VD, EPFL → Renens VD, gare (arr. 6h19)\\ntrajet à \r\n" +
                " pied (3 min)\\n6h26 Renens VD (voie 4) → Lausanne (arr. 6h33 voie 5)\\nchang\r\n" +
                " ement (5 min)\\n6h40 Lausanne (voie 1) → Romont FR (arr. 7h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n7h22 Romont FR (voie 1) → Bulle (arr. 7h41 voie 2)\\nchange\r\n" +
                " ment (3 min)\\n7h50 Bulle (voie 4) → Gruyères (arr. 7h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:7b4551bb-9a0d-466a-863b-a8859f06b2d6\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T063300\r\n" +
                "DTEND:20250318T082800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:6h33 Ecublens VD, EPFL → Renens VD, gare (arr. 6h39)\\ntrajet à \r\n" +
                " pied (3 min)\\n6h50 Renens VD (voie 5) → Palézieux (arr. 7h16 voie 3)\\nchan\r\n" +
                " gement (3 min)\\n7h19 Palézieux (voie 12) → Gruyères (arr. 8h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:affdf7c2-cb21-4fff-b77e-1f61fe0d04cd\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T065700\r\n" +
                "DTEND:20250318T085700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:6h57 Ecublens VD, EPFL → Renens VD, gare (arr. 7h04)\\ntrajet à \r\n" +
                " pied (3 min)\\n7h08 Renens VD (voie 5) → Lausanne (arr. 7h14 voie 1)\\nchang\r\n" +
                " ement (5 min)\\n7h21 Lausanne (voie 70) → Palézieux (arr. 7h40 voie 2)\\ncha\r\n" +
                " ngement (3 min)\\n7h49 Palézieux (voie 11) → Gruyères (arr. 8h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:c6ee1102-7dd7-4503-802e-e855cc983c30\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T071300\r\n" +
                "DTEND:20250318T085700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:7h13 Ecublens VD, EPFL → Renens VD, gare (arr. 7h19)\\ntrajet à \r\n" +
                " pied (3 min)\\n7h26 Renens VD (voie 4) → Lausanne (arr. 7h33 voie 5)\\nchang\r\n" +
                " ement (5 min)\\n7h40 Lausanne (voie 1) → Romont FR (arr. 8h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n8h22 Romont FR (voie 1) → Bulle (arr. 8h41 voie 2)\\nchange\r\n" +
                " ment (3 min)\\n8h50 Bulle (voie 4) → Gruyères (arr. 8h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:3e379256-7f58-456f-8af8-75f470db58ff\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T073800\r\n" +
                "DTEND:20250318T092800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:7h38 Ecublens VD, EPFL → Renens VD, gare (arr. 7h44)\\ntrajet à \r\n" +
                " pied (3 min)\\n7h50 Renens VD (voie 5) → Palézieux (arr. 8h16 voie 3)\\nchan\r\n" +
                " gement (3 min)\\n8h19 Palézieux (voie 12) → Gruyères (arr. 9h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:936f3126-0973-46b5-8fe0-f224b20e0c8d\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T075800\r\n" +
                "DTEND:20250318T095700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:7h58 Ecublens VD, EPFL → Renens VD, gare (arr. 8h04)\\ntrajet à \r\n" +
                " pied (3 min)\\n8h08 Renens VD (voie 5) → Lausanne (arr. 8h14 voie 1)\\nchang\r\n" +
                " ement (5 min)\\n8h21 Lausanne (voie 70) → Palézieux (arr. 8h40 voie 2)\\ncha\r\n" +
                " ngement (3 min)\\n8h49 Palézieux (voie 12) → Gruyères (arr. 9h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:c2f1b57f-88ee-4775-a569-3648212f0153\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T081300\r\n" +
                "DTEND:20250318T095700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:8h13 Ecublens VD, EPFL → Renens VD, gare (arr. 8h19)\\ntrajet à \r\n" +
                " pied (3 min)\\n8h26 Renens VD (voie 4) → Lausanne (arr. 8h33 voie 5)\\nchang\r\n" +
                " ement (5 min)\\n8h40 Lausanne (voie 1) → Romont FR (arr. 9h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n9h22 Romont FR (voie 1) → Bulle (arr. 9h41 voie 2)\\nchange\r\n" +
                " ment (3 min)\\n9h50 Bulle (voie 4) → Gruyères (arr. 9h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:0d8f2295-ca5e-4ded-b9aa-013ecd2ffc58\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T083800\r\n" +
                "DTEND:20250318T102800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:8h38 Ecublens VD, EPFL → Renens VD, gare (arr. 8h44)\\ntrajet à \r\n" +
                " pied (3 min)\\n8h50 Renens VD (voie 5) → Palézieux (arr. 9h16 voie 3)\\nchan\r\n" +
                " gement (3 min)\\n9h19 Palézieux (voie 12) → Gruyères (arr. 10h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:e9d83433-c4e2-4953-8921-ee765ddbfd82\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T085800\r\n" +
                "DTEND:20250318T105700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:8h58 Ecublens VD, EPFL → Renens VD, gare (arr. 9h04)\\ntrajet à \r\n" +
                " pied (3 min)\\n9h08 Renens VD (voie 3) → Lausanne (arr. 9h14 voie 1)\\nchang\r\n" +
                " ement (5 min)\\n9h21 Lausanne (voie 70) → Palézieux (arr. 9h40 voie 2)\\ncha\r\n" +
                " ngement (3 min)\\n9h49 Palézieux (voie 12) → Gruyères (arr. 10h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:e6726eb3-6136-4b49-a30a-cde7d0c5847c\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T091300\r\n" +
                "DTEND:20250318T105700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:9h13 Ecublens VD, EPFL → Renens VD, gare (arr. 9h19)\\ntrajet à \r\n" +
                " pied (3 min)\\n9h26 Renens VD (voie 4) → Lausanne (arr. 9h33 voie 5)\\nchang\r\n" +
                " ement (5 min)\\n9h40 Lausanne (voie 1) → Romont FR (arr. 10h13 voie 2)\\ncha\r\n" +
                " ngement (3 min)\\n10h22 Romont FR (voie 1) → Bulle (arr. 10h41 voie 2)\\ncha\r\n" +
                " ngement (3 min)\\n10h50 Bulle (voie 4) → Gruyères (arr. 10h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:9bb93693-b7d9-4743-890e-11f31ad74b16\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T093800\r\n" +
                "DTEND:20250318T112800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:9h38 Ecublens VD, EPFL → Renens VD, gare (arr. 9h44)\\ntrajet à \r\n" +
                " pied (3 min)\\n9h50 Renens VD (voie 5) → Palézieux (arr. 10h16 voie 3)\\ncha\r\n" +
                " ngement (3 min)\\n10h19 Palézieux (voie 12) → Gruyères (arr. 11h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:c83077b6-8663-4479-9c62-426999eb38f1\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T095800\r\n" +
                "DTEND:20250318T115700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:9h58 Ecublens VD, EPFL → Renens VD, gare (arr. 10h04)\\ntrajet à\r\n" +
                "  pied (3 min)\\n10h08 Renens VD (voie 5) → Lausanne (arr. 10h14 voie 1)\\nch\r\n" +
                " angement (5 min)\\n10h21 Lausanne (voie 70) → Palézieux (arr. 10h40 voie 2)\r\n" +
                " \\nchangement (3 min)\\n10h49 Palézieux (voie 12) → Gruyères (arr. 11h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:3941fff8-323c-44f7-823e-324f4ea74ed3\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T101300\r\n" +
                "DTEND:20250318T115700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:10h13 Ecublens VD, EPFL → Renens VD, gare (arr. 10h19)\\ntrajet \r\n" +
                " à pied (3 min)\\n10h26 Renens VD (voie 4) → Lausanne (arr. 10h33 voie 5)\\nc\r\n" +
                " hangement (5 min)\\n10h40 Lausanne (voie 1) → Romont FR (arr. 11h13 voie 2)\r\n" +
                " \\nchangement (3 min)\\n11h22 Romont FR (voie 1) → Bulle (arr. 11h41 voie 2)\r\n" +
                " \\nchangement (3 min)\\n11h50 Bulle (voie 4) → Gruyères (arr. 11h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:068ac79b-0922-4dd9-ab3f-d9996e28b8df\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T103800\r\n" +
                "DTEND:20250318T122800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:10h38 Ecublens VD, EPFL → Renens VD, gare (arr. 10h44)\\ntrajet \r\n" +
                " à pied (3 min)\\n10h50 Renens VD (voie 5) → Palézieux (arr. 11h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n11h19 Palézieux (voie 12) → Gruyères (arr. 12h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:2e219fae-a73f-41a1-bc3e-d1ee408a8234\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T105600\r\n" +
                "DTEND:20250318T125100\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:10h56 Ecublens VD, EPFL → Renens VD, gare (arr. 11h02)\\ntrajet \r\n" +
                " à pied (3 min)\\n11h08 Renens VD (voie 3) → Lausanne (arr. 11h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n11h21 Lausanne (voie 70) → Palézieux (arr. 11h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n11h49 Palézieux (voie 12) → Gruyères (arr. 12h51 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:f854be5f-e7ac-4cd8-a4cf-aea56df819dc\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T111700\r\n" +
                "DTEND:20250318T125100\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:11h17 Ecublens VD, EPFL → Lausanne, Vigie (arr. 11h28)\\ntrajet \r\n" +
                " à pied (2 min)\\n11h30 Lausanne, Cécil → Lausanne, gare (arr. 11h35)\\ntraje\r\n" +
                " t à pied (5 min)\\n11h40 Lausanne (voie 1) → Romont FR (arr. 12h13 voie 2)\\\r\n" +
                " nchangement (3 min)\\n12h22 Romont FR (voie 1) → Bulle (arr. 12h41 voie 2)\\\r\n" +
                " nchangement (3 min)\\n12h44 Bulle (voie 4) → Gruyères (arr. 12h51 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:efe8568a-d051-4930-ba83-7e323f493485\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T114000\r\n" +
                "DTEND:20250318T132800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:11h40 Ecublens VD, EPFL → Renens VD, gare (arr. 11h46)\\ntrajet \r\n" +
                " à pied (3 min)\\n11h50 Renens VD (voie 5) → Palézieux (arr. 12h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n12h19 Palézieux (voie 12) → Gruyères (arr. 13h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:00e27599-5244-497a-a6c6-6d8963988b98\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T115500\r\n" +
                "DTEND:20250318T135700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:11h55 Ecublens VD, EPFL → Renens VD, gare (arr. 12h01)\\ntrajet \r\n" +
                " à pied (3 min)\\n12h08 Renens VD (voie 5) → Lausanne (arr. 12h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n12h21 Lausanne (voie 70) → Palézieux (arr. 12h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n12h49 Palézieux (voie 12) → Gruyères (arr. 13h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:4b8c0fc9-6dab-4aa6-8a3e-b8be56c4c9c6\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T121700\r\n" +
                "DTEND:20250318T135700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:12h17 Ecublens VD, EPFL → Lausanne, Flon (arr. 12h30)\\nchangeme\r\n" +
                " nt (2 min)\\n12h33 Lausanne, Flon → Lausanne, gare (arr. 12h34)\\ntrajet à p\r\n" +
                " ied (5 min)\\n12h40 Lausanne (voie 1) → Romont FR (arr. 13h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n13h22 Romont FR (voie 1) → Bulle (arr. 13h41 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n13h50 Bulle (voie 4) → Gruyères (arr. 13h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:5c6a2a7e-2076-417a-ada9-b6632938ad82\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T124000\r\n" +
                "DTEND:20250318T142800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:12h40 Ecublens VD, EPFL → Renens VD, gare (arr. 12h46)\\ntrajet \r\n" +
                " à pied (3 min)\\n12h50 Renens VD (voie 5) → Palézieux (arr. 13h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n13h19 Palézieux (voie 12) → Gruyères (arr. 14h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:33a730d9-d5a9-41b4-bb8f-560f9bf41c18\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T125500\r\n" +
                "DTEND:20250318T145700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:12h55 Ecublens VD, EPFL → Renens VD, gare (arr. 13h01)\\ntrajet \r\n" +
                " à pied (3 min)\\n13h08 Renens VD (voie 5) → Lausanne (arr. 13h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n13h21 Lausanne (voie 70) → Palézieux (arr. 13h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n13h49 Palézieux (voie 12) → Gruyères (arr. 14h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:c89737e1-680a-4225-a832-b0c4df397b03\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T131700\r\n" +
                "DTEND:20250318T145700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:13h17 Ecublens VD, EPFL → Lausanne, Vigie (arr. 13h28)\\ntrajet \r\n" +
                " à pied (2 min)\\n13h30 Lausanne, Cécil → Lausanne, gare (arr. 13h35)\\ntraje\r\n" +
                " t à pied (5 min)\\n13h40 Lausanne (voie 1) → Romont FR (arr. 14h13 voie 2)\\\r\n" +
                " nchangement (3 min)\\n14h22 Romont FR (voie 1) → Bulle (arr. 14h41 voie 2)\\\r\n" +
                " nchangement (3 min)\\n14h50 Bulle (voie 4) → Gruyères (arr. 14h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:f4cc9438-1947-4b29-add0-ae1dc9984b39\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T134000\r\n" +
                "DTEND:20250318T152800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:13h40 Ecublens VD, EPFL → Renens VD, gare (arr. 13h46)\\ntrajet \r\n" +
                " à pied (3 min)\\n13h50 Renens VD (voie 5) → Palézieux (arr. 14h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n14h19 Palézieux (voie 12) → Gruyères (arr. 15h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:734b3739-e245-4cd6-a7be-80d1284fbde8\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T135500\r\n" +
                "DTEND:20250318T155700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:13h55 Ecublens VD, EPFL → Renens VD, gare (arr. 14h01)\\ntrajet \r\n" +
                " à pied (3 min)\\n14h08 Renens VD (voie 5) → Lausanne (arr. 14h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n14h21 Lausanne (voie 70) → Palézieux (arr. 14h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n14h49 Palézieux (voie 12) → Gruyères (arr. 15h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:df4e88f8-5efb-4b63-b753-ae1fc1a33613\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T141700\r\n" +
                "DTEND:20250318T155700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:14h17 Ecublens VD, EPFL → Lausanne, Flon (arr. 14h30)\\nchangeme\r\n" +
                " nt (2 min)\\n14h34 Lausanne, Flon → Lausanne, gare (arr. 14h35)\\ntrajet à p\r\n" +
                " ied (5 min)\\n14h40 Lausanne (voie 1) → Romont FR (arr. 15h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n15h22 Romont FR (voie 1) → Bulle (arr. 15h41 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n15h50 Bulle (voie 4) → Gruyères (arr. 15h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:6261cfe6-470a-4a4f-8099-6e1ea10b7fdb\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T144000\r\n" +
                "DTEND:20250318T162800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:14h40 Ecublens VD, EPFL → Renens VD, gare (arr. 14h46)\\ntrajet \r\n" +
                " à pied (3 min)\\n14h50 Renens VD (voie 5) → Palézieux (arr. 15h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n15h19 Palézieux (voie 12) → Gruyères (arr. 16h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:dce6c3e4-ec7d-4ca5-8baa-631e5044429b\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T145500\r\n" +
                "DTEND:20250318T165100\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:14h55 Ecublens VD, EPFL → Renens VD, gare (arr. 15h01)\\ntrajet \r\n" +
                " à pied (3 min)\\n15h08 Renens VD (voie 3) → Lausanne (arr. 15h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n15h21 Lausanne (voie 70) → Palézieux (arr. 15h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n15h49 Palézieux (voie 12) → Gruyères (arr. 16h51 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:473726e6-aa5d-4566-adb6-e091c5838d19\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T151700\r\n" +
                "DTEND:20250318T165100\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:15h17 Ecublens VD, EPFL → Lausanne, Flon (arr. 15h30)\\nchangeme\r\n" +
                " nt (2 min)\\n15h32 Lausanne, Flon → Lausanne, gare (arr. 15h34)\\ntrajet à p\r\n" +
                " ied (5 min)\\n15h40 Lausanne (voie 1) → Romont FR (arr. 16h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n16h22 Romont FR (voie 1) → Bulle (arr. 16h41 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n16h44 Bulle (voie 4) → Gruyères (arr. 16h51 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:d794a6f2-fb6b-4614-9be6-511109264320\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T154000\r\n" +
                "DTEND:20250318T172800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:15h40 Ecublens VD, EPFL → Renens VD, gare (arr. 15h46)\\ntrajet \r\n" +
                " à pied (3 min)\\n15h50 Renens VD (voie 5) → Palézieux (arr. 16h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n16h19 Palézieux (voie 12) → Gruyères (arr. 17h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:499eb136-5231-454d-9269-8c50845b5bc3\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T155500\r\n" +
                "DTEND:20250318T175700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:15h55 Ecublens VD, EPFL → Renens VD, gare (arr. 16h01)\\ntrajet \r\n" +
                " à pied (3 min)\\n16h08 Renens VD (voie 5) → Lausanne (arr. 16h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n16h21 Lausanne (voie 70) → Palézieux (arr. 16h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n16h49 Palézieux (voie 12) → Gruyères (arr. 17h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:a0854354-469b-452f-9341-c2d3a85ebb57\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T161300\r\n" +
                "DTEND:20250318T175700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet \r\n" +
                " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc\r\n" +
                " hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\r\n" +
                " \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\r\n" +
                " \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:dc4bb7af-8e22-419a-a960-4722bc0b4693\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T163800\r\n" +
                "DTEND:20250318T182100\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:16h38 Ecublens VD, EPFL → Renens VD, gare (arr. 16h44)\\ntrajet \r\n" +
                " à pied (3 min)\\n16h50 Renens VD (voie 5) → Palézieux (arr. 17h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n17h19 Palézieux (voie 12) → Bulle (arr. 17h59 voie 4)\\\r\n" +
                " nchangement (3 min)\\n18h14 Bulle (voie 7) → Gruyères (arr. 18h21 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:e7771bba-3d3d-483e-b86c-9cabb9dbc311\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T163800\r\n" +
                "DTEND:20250318T182800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:16h38 Ecublens VD, EPFL → Renens VD, gare (arr. 16h44)\\ntrajet \r\n" +
                " à pied (3 min)\\n16h50 Renens VD (voie 5) → Palézieux (arr. 17h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n17h19 Palézieux (voie 12) → Gruyères (arr. 18h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:90cf3ad3-ac35-4b46-b0ec-c5fcc5fe41bd\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T165800\r\n" +
                "DTEND:20250318T185100\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:16h58 Ecublens VD, EPFL → Lausanne, Flon (arr. 17h12)\\nchangeme\r\n" +
                " nt (2 min)\\n17h14 Lausanne, Flon → Lausanne, gare (arr. 17h16)\\ntrajet à p\r\n" +
                " ied (5 min)\\n17h21 Lausanne (voie 70) → Palézieux (arr. 17h40 voie 2)\\ncha\r\n" +
                " ngement (3 min)\\n17h49 Palézieux (voie 12) → Gruyères (arr. 18h51 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:6e962dae-e8b0-49da-b692-e5cc35d77df3\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T171800\r\n" +
                "DTEND:20250318T185100\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:17h18 Ecublens VD, EPFL → Lausanne, Flon (arr. 17h32)\\nchangeme\r\n" +
                " nt (2 min)\\n17h34 Lausanne, Flon → Lausanne, gare (arr. 17h35)\\ntrajet à p\r\n" +
                " ied (5 min)\\n17h40 Lausanne (voie 1) → Romont FR (arr. 18h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n18h22 Romont FR (voie 1) → Bulle (arr. 18h41 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n18h44 Bulle (voie 4) → Gruyères (arr. 18h51 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:f247e2bc-7d8a-488f-8e45-089c407fcd5a\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T173800\r\n" +
                "DTEND:20250318T192800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:17h38 Ecublens VD, EPFL → Renens VD, gare (arr. 17h44)\\ntrajet \r\n" +
                " à pied (3 min)\\n17h50 Renens VD (voie 5) → Palézieux (arr. 18h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n18h19 Palézieux (voie 12) → Gruyères (arr. 19h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:d5a17238-72df-460f-984e-b3ba86c66851\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T175800\r\n" +
                "DTEND:20250318T195700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:17h58 Ecublens VD, EPFL → Renens VD, gare (arr. 18h04)\\ntrajet \r\n" +
                " à pied (3 min)\\n18h08 Renens VD (voie 5) → Lausanne (arr. 18h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n18h21 Lausanne (voie 70) → Palézieux (arr. 18h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n18h49 Palézieux (voie 12) → Gruyères (arr. 19h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:bce810f0-5db2-4562-a2db-cd5c56264ad2\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T181300\r\n" +
                "DTEND:20250318T195700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:18h13 Ecublens VD, EPFL → Renens VD, gare (arr. 18h19)\\ntrajet \r\n" +
                " à pied (3 min)\\n18h26 Renens VD (voie 4) → Lausanne (arr. 18h33 voie 5)\\nc\r\n" +
                " hangement (5 min)\\n18h40 Lausanne (voie 1) → Romont FR (arr. 19h13 voie 2)\r\n" +
                " \\nchangement (3 min)\\n19h22 Romont FR (voie 1) → Bulle (arr. 19h41 voie 2)\r\n" +
                " \\nchangement (3 min)\\n19h50 Bulle (voie 4) → Gruyères (arr. 19h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:e0199f3e-1968-4ee1-9aef-957e6c11d192\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T183300\r\n" +
                "DTEND:20250318T202800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:18h33 Ecublens VD, EPFL → Renens VD, gare (arr. 18h39)\\ntrajet \r\n" +
                " à pied (3 min)\\n18h50 Renens VD (voie 5) → Palézieux (arr. 19h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n19h19 Palézieux (voie 12) → Gruyères (arr. 20h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:b9ac3876-b0a5-4d7e-b10d-868a94193af0\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T185800\r\n" +
                "DTEND:20250318T205700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:18h58 Ecublens VD, EPFL → Renens VD, gare (arr. 19h04)\\ntrajet \r\n" +
                " à pied (3 min)\\n19h08 Renens VD (voie 5) → Lausanne (arr. 19h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n19h21 Lausanne (voie 70) → Palézieux (arr. 19h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n19h49 Palézieux (voie 12) → Gruyères (arr. 20h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:a1a12ac3-5127-489d-8ee5-3ea2c4edb4b7\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T191300\r\n" +
                "DTEND:20250318T205700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:19h13 Ecublens VD, EPFL → Renens VD, gare (arr. 19h19)\\ntrajet \r\n" +
                " à pied (3 min)\\n19h26 Renens VD (voie 4) → Lausanne (arr. 19h33 voie 5)\\nc\r\n" +
                " hangement (5 min)\\n19h40 Lausanne (voie 1) → Romont FR (arr. 20h13 voie 2)\r\n" +
                " \\nchangement (3 min)\\n20h22 Romont FR (voie 1) → Bulle (arr. 20h41 voie 2)\r\n" +
                " \\nchangement (3 min)\\n20h50 Bulle (voie 4) → Gruyères (arr. 20h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:355038f1-394c-4db8-913a-67840ba8d13c\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T193800\r\n" +
                "DTEND:20250318T212800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:19h38 Ecublens VD, EPFL → Renens VD, gare (arr. 19h44)\\ntrajet \r\n" +
                " à pied (3 min)\\n19h50 Renens VD (voie 5) → Palézieux (arr. 20h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n20h19 Palézieux (voie 12) → Gruyères (arr. 21h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:a744d102-b1e6-46a0-9445-728b953d20b4\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T195600\r\n" +
                "DTEND:20250318T215700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:19h56 Ecublens VD, EPFL → Renens VD, gare (arr. 20h02)\\ntrajet \r\n" +
                " à pied (3 min)\\n20h08 Renens VD (voie 5) → Lausanne (arr. 20h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n20h21 Lausanne (voie 70) → Palézieux (arr. 20h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n20h49 Palézieux (voie 12) → Gruyères (arr. 21h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:f40c6630-df2a-4d64-a46d-d38734967966\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T201700\r\n" +
                "DTEND:20250318T215700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:20h17 Ecublens VD, EPFL → Lausanne, Flon (arr. 20h30)\\nchangeme\r\n" +
                " nt (2 min)\\n20h32 Lausanne, Flon → Lausanne, gare (arr. 20h34)\\ntrajet à p\r\n" +
                " ied (5 min)\\n20h40 Lausanne (voie 1) → Romont FR (arr. 21h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n21h22 Romont FR (voie 1) → Bulle (arr. 21h41 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n21h50 Bulle (voie 4) → Gruyères (arr. 21h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:0430162c-c4e9-49e7-83a3-45947d39efab\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T204100\r\n" +
                "DTEND:20250318T222800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:20h41 Ecublens VD, EPFL → Renens VD, gare (arr. 20h47)\\ntrajet \r\n" +
                " à pied (3 min)\\n20h50 Renens VD (voie 3) → Palézieux (arr. 21h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n21h19 Palézieux (voie 12) → Gruyères (arr. 22h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:909ca1e1-82c9-4d7f-8349-1b38ffc6264e\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T205600\r\n" +
                "DTEND:20250318T225700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:20h56 Ecublens VD, EPFL → Renens VD, gare (arr. 21h02)\\ntrajet \r\n" +
                " à pied (3 min)\\n21h08 Renens VD (voie 5) → Lausanne (arr. 21h14 voie 1)\\nc\r\n" +
                " hangement (5 min)\\n21h21 Lausanne (voie 70) → Palézieux (arr. 21h40 voie 2\r\n" +
                " )\\nchangement (3 min)\\n21h49 Palézieux (voie 12) → Gruyères (arr. 22h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:7b3e6cbd-33cb-4b52-9ff0-f2783f6c6210\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T211300\r\n" +
                "DTEND:20250318T225700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:21h13 Ecublens VD, EPFL → Lausanne, Flon (arr. 21h26)\\nchangeme\r\n" +
                " nt (2 min)\\n21h31 Lausanne, Flon → Lausanne, gare (arr. 21h33)\\ntrajet à p\r\n" +
                " ied (5 min)\\n21h40 Lausanne (voie 6) → Romont FR (arr. 22h13 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n22h22 Romont FR (voie 1) → Bulle (arr. 22h41 voie 2)\\nchan\r\n" +
                " gement (3 min)\\n22h50 Bulle (voie 4) → Gruyères (arr. 22h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:35a06fb2-3817-4a16-b1b1-c41b35bbc1d0\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T213300\r\n" +
                "DTEND:20250318T232800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:21h33 Ecublens VD, EPFL → Renens VD, gare (arr. 21h39)\\ntrajet \r\n" +
                " à pied (3 min)\\n21h50 Renens VD (voie 3) → Palézieux (arr. 22h16 voie 3)\\n\r\n" +
                " changement (3 min)\\n22h19 Palézieux (voie 12) → Gruyères (arr. 23h28 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:37ff4a58-1c50-465b-85f6-480d2723c30b\r\n" +
                "DTSTAMP:20250325T141103\r\n" +
                "DTSTART:20250318T214300\r\n" +
                "DTEND:20250318T235800\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:21h43 Ecublens VD, EPFL → Renens VD, gare (arr. 21h49)\\ntrajet \r\n" +
                " à pied (3 min)\\n22h01 Renens VD (voie 3) → Montreux (arr. 22h35 voie 3)\\nc\r\n" +
                " hangement (3 min)\\n22h43 Montreux (voie 7) → Montbovon (arr. 23h34 voie 2)\r\n" +
                " \\nchangement (2 min)\\n23h38 Montbovon (voie 3) → Gruyères (arr. 23h58 voie 1)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n");
    }

    static String deleteRemove(String s) {
        String[] t = s.split(":");
        for (int i = 5; i < t.length; i+=12) {
            t[i] = null;
            t[i+1] = null;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < t.length; i++) {
            if (t[i] != null) {
                builder.append(t[i]);
            }
        }
        return builder.toString();
    }
}
