package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Time;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdJourneyExtractorTest {




    @Test
    void journeysWorks1() throws IOException {
        List<Journey> js = JourneyExtractor.journeys(createProfile(), 7872);


        assertEquals("BEGIN:VCALENDAR\n" +
                "VERSION:2.0\n" +
                "PRODID:ReCHor\n" +
                "BEGIN:VEVENT\n" +
                "DTSTART:20250318T161300\n" +
                "DTEND:20250318T175700\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\n" +
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet \n" +
                " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc\n" +
                " hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\n" +
                " \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\n" +
                " \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\n" +
                "END:VEVENT\n" +
                "END:VCALENDAR", splitString(js.get(32)));



    }

    @Test
    void journeysWorks2() throws IOException {
        List<Journey> js = JourneyExtractor.journeys(createProfile(), 7872);

        assertEquals("BEGIN:VCALENDAR\n" +
                "VERSION:2.0\n" +
                "PRODID:ReCHor\n" +
                "BEGIN:VEVENT\n" +
                "DTSTART:20250318T053300\n" +
                "DTEND:20250318T072800\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\n" +
                "DESCRIPTION:5h33 Ecublens VD, EPFL → Renens VD, gare (arr. 5h39)\\ntrajet à \n" +
                " pied (3 min)\\n5h50 Renens VD (voie 5) → Palézieux (arr. 6h16 voie 3)\\nchan\n" +
                " gement (3 min)\\n6h19 Palézieux (voie 12) → Gruyères (arr. 7h28 voie 1)\n" +
                "END:VEVENT\n" +
                "END:VCALENDAR", splitString(js.get(0)));



    }

    @Test
    void journeysWorks3() throws IOException {
        List<Journey> js = JourneyExtractor.journeys(createProfile(), 78);

        assertEquals("BEGIN:VCALENDAR\n" +
                "VERSION:2.0\n" +
                "PRODID:ReCHor\n" +
                "BEGIN:VEVENT\n" +
                "DTSTART:20250318T211200\n" +
                "DTEND:20250318T232800\n" +
                "SUMMARY:Aarburg, Höhe → Gruyères\n" +
                "DESCRIPTION:21h12 Aarburg, Höhe → Olten, Bahnhof (arr. 21h20 quai B4)\\ntraj\n" +
                " et à pied (5 min)\\n21h29 Olten (voie 11) → Bern (arr. 21h56 voie 4)\\nchang\n" +
                " ement (6 min)\\n22h04 Bern (voie 3) → Romont FR (arr. 22h44 voie 1)\\nchange\n" +
                " ment (3 min)\\n22h52 Romont FR (voie 1) → Bulle (arr. 23h11 voie 2)\\nchange\n" +
                " ment (3 min)\\n23h20 Bulle (voie 4) → Gruyères (arr. 23h28 voie 1)\n" +
                "END:VEVENT\n" +
                "END:VCALENDAR", splitString(js.get(32)));





    }
    @Test
    void journeysWorks4() throws IOException {
        List<Journey> js = JourneyExtractor.journeys(createProfile(), 0);

        assertEquals("BEGIN:VCALENDAR\n" +
                "VERSION:2.0\n" +
                "PRODID:ReCHor\n" +
                "BEGIN:VEVENT\n" +
                "DTSTART:20250318T042000\n" +
                "DTEND:20250318T092800\n" +
                "SUMMARY:Aach (Hegau), Aachquelle → Gruyères\n" +
                "DESCRIPTION:4h20 Aach (Hegau), Aachquelle → Singen (Htw), Bahnhof/KARSTADT \n" +
                " (arr. 4h49)\\ntrajet à pied (5 min)\\n5h41 Singen (Hohentwiel) (voie 1) → Sc\n" +
                " haffhausen (arr. 5h54 voie 5)\\nchangement (3 min)\\n6h17 Schaffhausen (voie\n" +
                "  3) → Zürich HB (arr. 6h55 voie 5)\\nchangement (7 min)\\n7h02 Zürich HB (vo\n" +
                " ie 31) → Bern (arr. 7h58 voie 7)\\nchangement (6 min)\\n8h09 Bern (quai E-H)\n" +
                "  → Bulle (arr. 9h11 voie 2)\\nchangement (3 min)\\n9h20 Bulle (voie 4) → Gru\n" +
                " yères (arr. 9h28 voie 1)\n" +
                "END:VEVENT\n" +
                "END:VCALENDAR", splitString(js.get(0)));
    }

    @Test
    void journeyWorks5() throws IOException {
        List<Journey> js = JourneyExtractor.journeys(createProfile(), 130);

        assertEquals("BEGIN:VCALENDAR\n" +
                "VERSION:2.0\n" +
                "PRODID:ReCHor\n" +
                "BEGIN:VEVENT\n" +
                "DTSTART:20250318T161500\n" +
                "DTEND:20250318T192800\n" +
                "SUMMARY:Achseten, Höchst/Skilift → Gruyères\n" +
                "DESCRIPTION:16h15 Achseten, Höchst/Skilift → Frutigen, Bahnhof (arr. 16h55)\n" +
                " \\ntrajet à pied (3 min)\\n17h01 Frutigen (voie 1) → Spiez (arr. 17h14 voie \n" +
                " 4)\\nchangement (4 min)\\n17h23 Spiez (voie 2) → Bern (arr. 17h56 voie 4)\\nc\n" +
                " hangement (6 min)\\n18h09 Bern (quai E-H) → Bulle (arr. 19h11 voie 2)\\nchan\n" +
                " gement (3 min)\\n19h20 Bulle (voie 4) → Gruyères (arr. 19h28 voie 1)\n" +
                "END:VEVENT\n" +
                "END:VCALENDAR", splitString(js.get(4)));
    }

    @Test
    void journeyWorks6() throws IOException{
        List<Journey> js = JourneyExtractor.journeys(createProfile(), 18532);

        System.out.println(splitString(js.get(178)));


    }




    Profile readProfile(TimeTable timeTable, LocalDate date, int arrStationId) throws IOException {
        Path directory = Path.of("timetable");
        Path path = directory.resolve("profile_" + date + "_" + arrStationId + ".txt");
        try (BufferedReader r = Files.newBufferedReader(path)) {
            Profile.Builder profileB = new Profile.Builder(timeTable, date, arrStationId);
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


    Profile createProfile() throws IOException{
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        return readProfile(t, date, 11486);
    }

    String splitString(Journey journey){
        List<String> actual = new ArrayList<>(List.of(JourneyIcalConverter.toIcalendar(journey).split("\\r\\n")));
        //remove the DTSTAMP and UID
        actual.remove(5); actual.remove(4);
        return String.join("\n", actual);
    }






}