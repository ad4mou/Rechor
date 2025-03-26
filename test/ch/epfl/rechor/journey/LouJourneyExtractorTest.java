package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.*;
import ch.epfl.rechor.timetable.mapped.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LouJourneyExtractorTest {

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

    @Test
    void JourneyExtractorGivenTest() throws IOException
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p,7872);
        String j = JourneyIcalConverter.toIcalendar(js.get(32));

        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();

        String expectedJourneyIcal = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250318T161300\r\n" +
                "DTEND:20250318T175700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare \\(arr\\. 16h19\\)\\\\ntrajet \r\n" +
                " à pied \\(3 min\\)\\\\n16h26 Renens VD \\(voie 4\\) → Lausanne \\(arr\\. 16h33 voie 5\\)\\\\nc\r\n" +
                " hangement \\(5 min\\)\\\\n16h40 Lausanne \\(voie 1\\) → Romont FR \\(arr\\. 17h13 voie 2\\)\r\n" +
                " \\\\nchangement \\(3 min\\)\\\\n17h22 Romont FR \\(voie 1\\) → Bulle \\(arr\\. 17h41 voie 2\\)\r\n" +
                " \\\\nchangement \\(3 min\\)\\\\n17h50 Bulle \\(voie 4\\) → Gruyères \\(arr\\. 17h57 voie 2\\)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";

        Pattern pattern = Pattern.compile(expectedJourneyIcal);
        Matcher matcher = pattern.matcher(j);

        System.out.println(expectedJourneyIcal);
        System.out.println(j);

        Assertions.assertTrue(matcher.find());
    }

    @Test
    void JourneyExtractorTestOnNonTrivialInput1() throws IOException
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p,14567);
        String j = JourneyIcalConverter.toIcalendar(js.get(32));

        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();

        String expectedJourneyIcal = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250318T162300\r\n" +
                "DTEND:20250318T192800\r\n" +
                "SUMMARY:La Chaux-de-Fonds, MUZOO → Gruyères\r\n" +
                "DESCRIPTION:16h23 La Chaux-de-Fonds, MUZOO → La Chaux-de-Fonds, gare \\(arr\\. \r\n" +
                " 16h27 quai E\\)\\\\ntrajet à pied \\(4 min\\)\\\\n16h32 La Chaux-de-Fonds \\(voie 4\\) → B\r\n" +
                " iel/Bienne \\(arr. 17h12 voie 1\\)\\\\nchangement \\(4 min\\)\\\\n17h24 Biel/Bienne \\(qua\r\n" +
                " i AB\\) → Bern \\(arr\\. 18h00 quai A-D\\)\\\\nchangement \\(6 min\\)\\\\n18h09 Bern \\(quai E\r\n" +
                " -H\\) → Bulle \\(arr\\. 19h11 voie 2\\)\\\\nchangement \\(3 min\\)\\\\n19h20 Bulle \\(voie 4\\) \r\n" +
                " → Gruyères \\(arr\\. 19h28 voie 1\\)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";

        Pattern pattern = Pattern.compile(expectedJourneyIcal);
        Matcher matcher = pattern.matcher(j);

        System.out.println(expectedJourneyIcal);
        System.out.println(j);

        Assertions.assertTrue(matcher.find());
    }

    @Test
    void JourneyExtractorTestOnError() throws IOException
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p,11485);
        String j = JourneyIcalConverter.toIcalendar(js.get(12));

        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();

        String expectedJourneyIcal = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250318T121300\r\n" +
                "DTEND:20250318T152800\r\n" +
                "SUMMARY:Grütschalp → Gruyères\r\n" +
                "DESCRIPTION:12h13 Grütschalp → Lauterbrunnen \\(Seilbahn\\) \\(arr\\. 12h17\\)\\\\ntraje\r\n" +
                " t à pied \\(3 min\\)\\\\n12h31 Lauterbrunnen \\(voie 2\\) → Interlaken Ost \\(arr\\. 12h5\r\n" +
                " 3 quai A\\)\\\\nchangement \\(5 min\\)\\\\n12h59 Interlaken Ost \\(voie 7\\) → Bern \\(arr\\. \r\n" +
                " 13h56 voie 4\\)\\\\nchangement \\(6 min\\)\\\\n14h09 Bern \\(quai E-H\\) → Bulle \\(arr\\. 15h\r\n" +
                " 11 voie 2\\)\\\\nchangement \\(3 min\\)\\\\n15h20 Bulle \\(voie 4\\) → Gruyères \\(arr\\. 15h2\r\n" +
                " 8 voie 1\\)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";

        Pattern pattern = Pattern.compile(expectedJourneyIcal);
        Matcher matcher = pattern.matcher(j);

        System.out.println(expectedJourneyIcal);
        System.out.println(j);

        Assertions.assertTrue(matcher.find());
    }

    @Test
    void JourneyExtractorTestOnError2() throws IOException //trajet WTF de A à A
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p,11486);

        Assertions.assertDoesNotThrow(()->JourneyIcalConverter.toIcalendar(js.get(8)));
        System.out.println(JourneyIcalConverter.toIcalendar(js.get(0)));
    }

    @Test
    void JourneyExtractorTestOnNonTrivialInput() throws IOException
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p,0);
        String j = JourneyIcalConverter.toIcalendar(js.get(0));

        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();

        String expectedJourneyIcal = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250318T042000\r\n" +
                "DTEND:20250318T092800\r\n" +
                "SUMMARY:Aach \\(Hegau\\), Aachquelle → Gruyères\r\n" +
                "DESCRIPTION:4h20 Aach \\(Hegau\\), Aachquelle → Singen \\(Htw\\), Bahnhof/KARSTADT \r\n" +
                " \\(arr\\. 4h49\\)\\\\ntrajet à pied \\(5 min\\)\\\\n5h41 Singen \\(Hohentwiel\\) \\(voie 1\\) → Sc\r\n" +
                " haffhausen \\(arr\\. 5h54 voie 5\\)\\\\nchangement \\(3 min\\)\\\\n6h17 Schaffhausen \\(voie\r\n" +
                "  3\\) → Zürich HB \\(arr\\. 6h55 voie 5\\)\\\\nchangement \\(7 min\\)\\\\n7h02 Zürich HB \\(vo\r\n" +
                " ie 31\\) → Bern \\(arr\\. 7h58 voie 7\\)\\\\nchangement \\(6 min\\)\\\\n8h09 Bern \\(quai E-H\\)\r\n" +
                "  → Bulle \\(arr\\. 9h11 voie 2\\)\\\\nchangement \\(3 min\\)\\\\n9h20 Bulle \\(voie 4\\) → Gru\r\n" +
                " yères \\(arr\\. 9h28 voie 1\\)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";

        Pattern pattern = Pattern.compile(expectedJourneyIcal);
        Matcher matcher = pattern.matcher(j);

        System.out.println(expectedJourneyIcal);
        System.out.println(j);

        Assertions.assertTrue(matcher.find());
    }

    @Test
    void JourneyExtractorTestOnNonTrivialInput2() throws IOException//Un changement + trajet à pied
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p,8450);//ne fonctionne pas avec 8451, c'est possible de ne pas avoir de trajet possible
        String j = JourneyIcalConverter.toIcalendar(js.get(2));

        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();

        String expectedJourneyIcal = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250318T072000\r\n" +
                "DTEND:20250318T072500\r\n" +
                "SUMMARY:Epagny, centre → Gruyères\r\n" +
                "DESCRIPTION:7h20 Epagny, centre → Gruyères, gare \\(arr\\. 7h23\\)\\\\ntrajet à pied\r\n" +
                "  \\(2 min\\)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";

        Pattern pattern = Pattern.compile(expectedJourneyIcal);
        Matcher matcher = pattern.matcher(j);

        System.out.println(expectedJourneyIcal);
        System.out.println(j);

        Assertions.assertTrue(matcher.find());
    }

    @Test
    void JourneyExtractorTestOnNonTrivialInput3() throws IOException //trajet à pied au début
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        System.out.println(p.timeTable().stations().name(11487));
        List<Journey> js = JourneyExtractor.journeys(p,15285);
        String j = JourneyIcalConverter.toIcalendar(js.get(2));

        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();

        String expectedJourneyIcal = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250318T053500\r\n" +
                "DTEND:20250318T065100\r\n" +
                "SUMMARY:Lausanne, gare → Gruyères\r\n" +
                "DESCRIPTION:trajet à pied \\(5 min\\)\\\\n5h40 Lausanne \\(voie 1\\) → Romont FR \\(arr\\.\r\n" +
                "  6h13 voie 2\\)\\\\nchangement \\(3 min\\)\\\\n6h22 Romont FR \\(voie 1\\) → Bulle \\(arr\\. 6\r\n" +
                " h41 voie 2\\)\\\\nchangement \\(3 min\\)\\\\n6h44 Bulle \\(voie 4\\) → Gruyères \\(arr\\. 6h51\r\n" +
                "  voie 2\\)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";

        Pattern pattern = Pattern.compile(expectedJourneyIcal);
        Matcher matcher = pattern.matcher(j);
        System.out.println(j);

        System.out.println(expectedJourneyIcal);

        //Assertions.assertEquals(expectedJourneyIcal, j);
        System.out.println(j);

        Assertions.assertTrue(matcher.find());

        Assertions.assertDoesNotThrow(()->JourneyIcalConverter.toIcalendar(js.get(2)));
        System.out.println(JourneyIcalConverter.toIcalendar(js.get(2)));
    }

    @Test
    void JourneyExtractorTestOnNonTrivialInputGetLast() throws IOException //trajet à pied au début
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        System.out.println(p.timeTable().stations().name(11487));
        List<Journey> js = JourneyExtractor.journeys(p,15285);
        String j = JourneyIcalConverter.toIcalendar(js.getLast());

        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter fmtMouth = DateTimeFormatter.ofPattern("MM");
        String day = (LocalDateTime.now().getDayOfMonth() >= 10) ? "" + LocalDateTime.now().getDayOfMonth() : "0" + LocalDateTime.now().getDayOfMonth();

        String expectedJourneyIcal = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\r\n" +
                "DTSTAMP:" + time.getYear() + fmtMouth.format(time.getMonth()) + day + "T[0-2][0-9][0-6][0-9][0-6][0-9]\r\n" +
                "DTSTART:20250318T220900\r\n" +
                "DTEND:20250318T235800\r\n" +
                "SUMMARY:Lausanne, gare → Gruyères\r\n" +
                "DESCRIPTION:trajet à pied \\(5 min\\)\\\\n22h14 Lausanne \\(voie 3\\) → Montreux \\(arr\\.\r\n" +
                "  22h35 voie 3\\)\\\\nchangement \\(3 min\\)\\\\n22h43 Montreux \\(voie 7\\) → Montbovon \\(a\r\n" +
                " rr\\. 23h34 voie 2\\)\\\\nchangement \\(2 min\\)\\\\n23h38 Montbovon \\(voie 3\\) → Gruyères\r\n" +
                "  \\(arr\\. 23h58 voie 1\\)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";

        Pattern pattern = Pattern.compile(expectedJourneyIcal);
        Matcher matcher = pattern.matcher(j);

        System.out.println(expectedJourneyIcal);
        System.out.println(j);

        Assertions.assertTrue(matcher.find());

        Assertions.assertDoesNotThrow(()->JourneyIcalConverter.toIcalendar(js.get(2)));
        System.out.println(JourneyIcalConverter.toIcalendar(js.get(2)));
    }

    @Test
    void JourneyExtractorTestOnNonTrivialInput4() throws IOException //test WTF
    {
        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p,11487);

        Assertions.assertDoesNotThrow(()->JourneyIcalConverter.toIcalendar(js.get(8)));
        System.out.println(JourneyIcalConverter.toIcalendar(js.get(30)));
    }















//    @Test
//    void JourneyExtractorTestOnNonTrivialInput() throws IOException
//    {
//        Profile p1 = generateProfile1();
//        System.out.println(p1.connections().size());
//        List<Journey> j1 = JourneyExtractor.journeys(p1,0);
//
//        Assertions.assertAll(
//                ()-> Assertions.assertEquals(j1.getFirst().arrStop(),new Stop("Ollon VD, bif. rte d'Antagnes","",0x4b6ca14,0x21141fa1))
//        );
//
//    }
//
//    //generate a profile for the station Otelfingen (24171), with 2 pareto, and 2 stations
//    private Profile generateProfile1() throws IOException{
//
//        final HexFormat hexFormat = HexFormat.ofDelimiter(" ");
//
//        Path path = Path.of("timetable");
//        List<String> stringTable = List.copyOf(Files.readAllLines(path.resolve("strings.txt"), StandardCharsets.ISO_8859_1));
//
//        //----Return a "list" of all station under consideration----//
//        byte[] bytesS = hexFormat.parseHex("5D 63 04 b6 ca 14 21 14 1f a1");//23907
//        Stations stations = new BufferedStations(stringTable, ByteBuffer.wrap(bytesS));
//
//        //----Return a "list" of all station aliases under consideration----//
//        byte[] bytesSA = hexFormat.parseHex("5D 6F 5D 6E");
//        StationAliases stationAliases = new BufferedStationAliases(stringTable,ByteBuffer.wrap(bytesSA) );
//
//        //----Return a "list" of all platforms----//
//        byte[] bytesP = hexFormat.parseHex("A2 3D 5D 70");
//        Platforms platforms = new BufferedPlatforms(stringTable, ByteBuffer.wrap(bytesP));
//
//        //----Return a "list" of all routes----//
//        byte[] bytesR = hexFormat.parseHex("5E 08 00");
//        Routes routes = new BufferedRoutes(stringTable, ByteBuffer.wrap(bytesR));
//
//        //----Return a "list" of all transfers, a transfer is a "Foot Leg"----//
//        byte[] bytesT = hexFormat.parseHex("8C DB A2 3D 10");
//        Transfers transfers = new BufferedTransfers(ByteBuffer.wrap(bytesT));
//
//        //----All ParetoFront (i.e. all optimal possible "journey" from a depStation to an arrStation) arriving at the station of the profile (from different station)----//
//        ParetoFront pF1 = new ParetoFront.Builder()
////                .add(0, 1, 0)
//                .add(14, 0, 0b11100000000)
//                .build();
//
//        List<ParetoFront> stationFront = new ArrayList<>();
//
//        stationFront.add(pF1);
//
//        LocalDate date = LocalDate.of(2025, 3, 18);
//
//        int arrStationID = 0x5E6B;//24171 Otelfingen
//        FileTimeTable FTT = new FileTimeTable(path,stringTable,stations,stationAliases,platforms,routes,transfers);
//        return new Profile(FTT, date, arrStationID, stationFront);
//    }
}
