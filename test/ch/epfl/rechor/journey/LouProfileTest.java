package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.*;
import ch.epfl.rechor.timetable.mapped.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

public class LouProfileTest {

    private final HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    private static final int ITERATION = 10;

    @Test
    void ProfileTestConstructorAndAccessors() throws IOException {

        Path path = Path.of("timetable");

        TimeTable timeTable = FileTimeTable.in(path);

        LocalDate date = LocalDate.now();

        int arrStationID = 0x5E6B;//24171 Otelfingen

        ParetoFront pF1= new ParetoFront.Builder()
                .add(PackedCriteria.pack(0,1,123))
                .add(14,0,12356)
                .build();
        ParetoFront pF2= new ParetoFront.Builder()
                .add(PackedCriteria.pack(1,2,123))
                .add(42,0,12356)
                .build();

        List<ParetoFront> stationFront = new ArrayList<>();
        stationFront.add(pF1);
        stationFront.add(pF2);

        Profile profile = new Profile(timeTable, date, arrStationID, stationFront);


        Assertions.assertAll(
                ()-> Assertions.assertEquals(timeTable, profile.timeTable()),//record create its own equals method.
                ()-> Assertions.assertEquals(date, profile.date()),
                ()-> Assertions.assertEquals(arrStationID, profile.arrStationId()),
                ()-> Assertions.assertEquals(stationFront, profile.stationFront()),

                ()-> Assertions.assertEquals(stationFront.getFirst(), profile.stationFront().getFirst()),
                ()-> Assertions.assertEquals(stationFront.getLast(), profile.stationFront().getLast()),

                ()-> Assertions.assertEquals(date.toString(), profile.date().toString())
                );
    }

    @Test
    void ProfileTestPublicMethodsTripsAndConnection() throws IOException {
        Path path = Path.of("timetable");
        List<String> stringTable = List.copyOf(Files.readAllLines(path.resolve("strings.txt"),
                StandardCharsets.ISO_8859_1));
        byte[] bytesS = hexFormat.parseHex("5D 63 04 b6 ca 14 21 14 1f a1");//23908
        Stations stations = new BufferedStations(stringTable, ByteBuffer.wrap(bytesS));

        byte[] bytesSA = hexFormat.parseHex("5D 6F 5D 6E");
        StationAliases stationAliases = new BufferedStationAliases(stringTable,ByteBuffer.wrap(bytesSA) );

        byte[] bytesP = hexFormat.parseHex("A2 3D 5D 70 5D 6F 5D 6F");
        Platforms platforms = new BufferedPlatforms(stringTable, ByteBuffer.wrap(bytesP));

        byte[] bytesR = hexFormat.parseHex("5E 08 00");
        Routes routes = new BufferedRoutes(stringTable, ByteBuffer.wrap(bytesR));

        byte[] bytesT = hexFormat.parseHex("8C DB A2 3D 10");
        Transfers transfers = new BufferedTransfers(ByteBuffer.wrap(bytesT));

        FileTimeTable filetimeTable = new FileTimeTable(path, stringTable, stations, stationAliases, platforms, routes, transfers);

        ParetoFront pF1 = new ParetoFront.Builder()
                .add(PackedCriteria.pack(0, 1, 123))
                .add(14, 0, 0b0000_0000_0000_0110_1010_0100 << 8 ^ 0b0011_1111)
                .build();
        ParetoFront pF2 = new ParetoFront.Builder()
                .add(PackedCriteria.pack(1, 2, 123))
                .add(42, 0, 0b0000011010100100)
                .build();

        List<ParetoFront> stationFront = new ArrayList<>();
        stationFront.add(pF1);
        stationFront.add(pF2);

        for (int j = 17; j < 23; j++) {
            LocalDate date = LocalDate.of(2025, 3, j);

            int arrStationID = 0x5E6B;//24171 Otelfingen

            Profile profile = new Profile(filetimeTable, date, arrStationID, stationFront);
            Connections actualConnection = profile.connections();
            Connections expectedConnection = filetimeTable.connectionsFor(date);

            System.out.println(actualConnection.size());
            for (int i = 0; i < actualConnection.size(); i++) {
                Assertions.assertEquals(expectedConnection.arrMins(i), actualConnection.arrMins(i));
                Assertions.assertEquals(expectedConnection.nextConnectionId(i), actualConnection.nextConnectionId(i));
                Assertions.assertEquals(expectedConnection.depMins(i), actualConnection.depMins(i));
                Assertions.assertEquals(expectedConnection.tripId(i), actualConnection.tripId(i));
                Assertions.assertEquals(expectedConnection.arrStopId(i), actualConnection.arrStopId(i));
                Assertions.assertEquals(expectedConnection.depStopId(i), actualConnection.depStopId(i));
            }

            Trips actualTrips = profile.trips();
            Trips expectedTrips = filetimeTable.tripsFor(date);

            System.out.println(actualTrips.size());
            for (int i = 0; i < actualTrips.size(); i++) {
                Assertions.assertEquals(expectedTrips.destination(i),actualTrips.destination(i));
                Assertions.assertEquals(expectedTrips.routeId(i), actualTrips.routeId(i));
            }
        }
    }

    @Test
    void ProfileTestPublicMethodsPareto() throws IOException {
        Path path = Path.of("timetable");
        List<String> stringTable = List.copyOf(Files.readAllLines(path.resolve("strings.txt"),
                StandardCharsets.ISO_8859_1));
        byte[] bytesS = hexFormat.parseHex("5D 63 04 b6 ca 14 21 14 1f a1");//23908
        Stations stations = new BufferedStations(stringTable, ByteBuffer.wrap(bytesS));

        byte[] bytesSA = hexFormat.parseHex("5D 6F 5D 6E");
        StationAliases stationAliases = new BufferedStationAliases(stringTable,ByteBuffer.wrap(bytesSA) );

        byte[] bytesP = hexFormat.parseHex("A2 3D 5D 70 5D 6F 5D 6F");
        Platforms platforms = new BufferedPlatforms(stringTable, ByteBuffer.wrap(bytesP));

        byte[] bytesR = hexFormat.parseHex("5E 08 00");
        Routes routes = new BufferedRoutes(stringTable, ByteBuffer.wrap(bytesR));

        byte[] bytesT = hexFormat.parseHex("8C DB A2 3D 10");
        Transfers transfers = new BufferedTransfers(ByteBuffer.wrap(bytesT));



        ParetoFront pF1 = new ParetoFront.Builder()
                .add(PackedCriteria.pack(0, 1, 0b0000_0000_0000_0110_1010_0100 << 8 ^ 0b0011_0101))
                .add(14, 0, 0b0000_0000_0000_0110_1010_0100 << 8 ^ 0b0011_1111)
                .build();
        ParetoFront pF2 = new ParetoFront.Builder()
                .add(PackedCriteria.pack(1, 2, 123))
                .add(42, 0, 0b0000011010100100)
                .build();
        ParetoFront pF3 = new ParetoFront.Builder()
                .add(PackedCriteria.pack(1, 2, 123))
                .add(42, 0, 0b0000011010100100)
                .build();
        ParetoFront pF4 = new ParetoFront.Builder()
                .add(PackedCriteria.pack(1, 2, 123))
                .add(42, 0, 0b0000011010100100)
                .build();
        ParetoFront pF5 = new ParetoFront.Builder()
                .add(PackedCriteria.pack(1, 2, 123))
                .add(42, 0, 0b0000011010100100)
                .build();

        List<ParetoFront> stationFront = new ArrayList<>();
        stationFront.add(pF1);
        stationFront.add(pF2);
        stationFront.add(pF3);
        stationFront.add(pF4);
        stationFront.add(pF5);


        FileTimeTable filetimeTable = new FileTimeTable(path, stringTable, stations, stationAliases, platforms, routes, transfers);
        LocalDate date = LocalDate.now();
        int arrStationID = 0x5E6B;//24171 Otelfingen
        Profile profile = new Profile(filetimeTable, date, arrStationID, stationFront);

        Assertions.assertEquals(pF1, profile.forStation(0));
        Assertions.assertEquals(pF2, profile.forStation(1));
        Assertions.assertEquals(pF3, profile.forStation(2));
        Assertions.assertEquals(pF4, profile.forStation(3));
        Assertions.assertEquals(pF5, profile.forStation(4));

        Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> profile.forStation(-1));
        Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> profile.forStation(5));
        Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> profile.forStation(76));
    }

    @Test
    void ProfileTestBuilderExceptionAndNull() throws IOException{
        Path path = Path.of("timetable");
        List<String> stringTable = List.copyOf(Files.readAllLines(path.resolve("strings.txt"),
                StandardCharsets.ISO_8859_1));
        byte[] bytesS = hexFormat.parseHex("5D 63 04 b6 ca 14 21 14 1f a1");//23908
        Stations stations = new BufferedStations(stringTable, ByteBuffer.wrap(bytesS));

        byte[] bytesSA = hexFormat.parseHex("5D 6F 5D 6E");
        StationAliases stationAliases = new BufferedStationAliases(stringTable,ByteBuffer.wrap(bytesSA) );

        byte[] bytesP = hexFormat.parseHex("A2 3D 5D 70 5D 6F 5D 6F");
        Platforms platforms = new BufferedPlatforms(stringTable, ByteBuffer.wrap(bytesP));

        byte[] bytesR = hexFormat.parseHex("5E 08 00");
        Routes routes = new BufferedRoutes(stringTable, ByteBuffer.wrap(bytesR));

        byte[] bytesT = hexFormat.parseHex("8C DB A2 3D 10");
        Transfers transfers = new BufferedTransfers(ByteBuffer.wrap(bytesT));


        ParetoFront pF1 = new ParetoFront.Builder()
                .add(PackedCriteria.pack(0, 1, 0b0000_0000_0000_0110_1010_0100 << 8 ^ 0b0011_0101))
                .add(14, 0, 0b0000_0000_0000_0110_1010_0100 << 8 ^ 0b0011_1111)
                .build();


        FileTimeTable fileTimeTable = new FileTimeTable(path, stringTable, stations, stationAliases, platforms, routes, transfers);
        LocalDate date = LocalDate.now();
        int arrStationID = 0x5E6B;//24171 Otelfingen

        Profile.Builder PBNull = new Profile.Builder(fileTimeTable, date, arrStationID);
        Profile.Builder PB = new Profile.Builder(fileTimeTable, date, arrStationID);
        Profile.Builder PB2 = new Profile.Builder(fileTimeTable, date, arrStationID);

        ParetoFront.Builder PFB = new ParetoFront.Builder().add(pF1.get(14,0));

        Assertions.assertAll(
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.setForStation(2, PFB)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.setForStation(Integer.MAX_VALUE, PFB)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.setForStation(Integer.MIN_VALUE, PFB)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.setForStation(-1, PFB)),

                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.forStation(4242)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.forStation(Integer.MAX_VALUE)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.forStation(Integer.MIN_VALUE)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.forStation(1)),
                ()-> Assertions.assertThrows(IndexOutOfBoundsException.class, ()-> PB.forStation(-1)),

                ()-> Assertions.assertDoesNotThrow(()->PB.forStation(0)),

                ()-> Assertions.assertNull(PBNull.forStation(0))
        );
    }


    @RepeatedTest(ITERATION)
    void ProfileTestBuilderOnNonTrivialInputsForStation() throws IOException{
        Path path = Path.of("timetable");
        TimeTable fileTimeTable = FileTimeTable.in(path);
        LocalDate date = LocalDate.now();

        int arrStationID = 0x5E6B;//24171 Otelfingen

        Profile.Builder profileBuilder = new Profile.Builder(fileTimeTable,date,arrStationID);

        Map<Integer, ParetoFront.Builder> map = new HashMap<>();

        Random rand = new Random();
        for (int i = 0; i < 50; i++) {
            int key = rand.nextInt(0,25000);

            int paretoIn = rand.nextInt(1,7);
            ParetoFront.Builder PFB = new ParetoFront.Builder();
            for (int j = 0; j < paretoIn; j++) {
                PFB.add(rand.nextInt(-240,2880),rand.nextInt(0,128), rand.nextInt());
            }

            profileBuilder.setForStation(key,PFB);

            map.put(key, PFB);
        }

        Set<Integer> keys = map.keySet();

        for(Integer k : keys)
        {
            Assertions.assertEquals(map.get(k), profileBuilder.forStation(k));
        }

    }

    @RepeatedTest(ITERATION)
    void ProfileTestBuilderOnNonTrivialInputsForTrips() throws IOException{
        Path path = Path.of("timetable");
        TimeTable fileTimeTable = FileTimeTable.in(path);
        LocalDate date = LocalDate.now();

        int arrStationID = 0x5E6B;//24171 Otelfingen

        Profile.Builder profileBuilder = new Profile.Builder(fileTimeTable,date,arrStationID);

        Map<Integer, ParetoFront.Builder> map = new HashMap<>();

        Random rand = new Random();
        for (int i = 0; i < 50; i++) {
            int key = rand.nextInt(0,25000);

            int paretoIn = rand.nextInt(1,7);
            ParetoFront.Builder PFB = new ParetoFront.Builder();
            for (int j = 0; j < paretoIn; j++) {
                PFB.add(rand.nextInt(-240,2880),rand.nextInt(0,128), rand.nextInt());
            }

            profileBuilder.setForTrip(key,PFB);

            map.put(key, PFB);
        }

        Set<Integer> keys = map.keySet();

        for(Integer k : keys)
        {
            Assertions.assertEquals(map.get(k), profileBuilder.forTrip(k));
        }

    }

    @RepeatedTest(ITERATION)
    void ProfileTestBuilderOnNonTrivialInputsNoInterferation() throws IOException{
        Path path = Path.of("timetable");
        TimeTable fileTimeTable = FileTimeTable.in(path);
        LocalDate date = LocalDate.now();

        int arrStationID = 0x5E6B;//24171 Otelfingen

        Profile.Builder profileBuilder = new Profile.Builder(fileTimeTable,date,arrStationID);

        Map<Integer, ParetoFront.Builder> map = new HashMap<>();


        Random rand = new Random();
        for (int i = 0; i < 50; i++) {
            int key = rand.nextInt(0,25000);

            int paretoIn = rand.nextInt(1,7);
            ParetoFront.Builder PFB = new ParetoFront.Builder();
            for (int j = 0; j < paretoIn; j++) {
                PFB.add(rand.nextInt(-240,2880),rand.nextInt(0,128), rand.nextInt());
            }

            profileBuilder.setForStation(key,PFB);
            profileBuilder.setForTrip(key,PFB);

            map.put(key, PFB);

        }

        Set<Integer> keys = map.keySet();

        for(Integer k : keys)
        {
            Assertions.assertEquals(map.get(k), profileBuilder.forTrip(k));
            Assertions.assertEquals(map.get(k), profileBuilder.forStation(k));
        }
    }

    @RepeatedTest(ITERATION)
    void ProfileTestBuilderBuild() throws IOException {
        Path path = Path.of("timetable");
        TimeTable fileTimeTable = FileTimeTable.in(path);
        LocalDate date = LocalDate.now();
        int arrStationID = 0x5E6B;//24171 Otelfingen
        Random rand = new Random();
        Map<Integer, ParetoFront.Builder> map = new HashMap<>();

        Profile.Builder profileBuilder = new Profile.Builder(fileTimeTable, date, arrStationID);


        for (int i = 0; i < 50; i++) {
            int key = rand.nextInt(0, 25000);
            int paretoIn = rand.nextInt(1, 7);

            ParetoFront.Builder PFB = new ParetoFront.Builder();

            for (int j = 0; j < paretoIn; j++) {
                PFB.add(rand.nextInt(-240, 2880), rand.nextInt(0, 128), rand.nextInt());
            }

            profileBuilder.setForStation(key, PFB);
            profileBuilder.setForTrip(key, PFB);

            map.put(key, PFB);
        }
        Profile prof = profileBuilder.build();

        Set<Integer> keys = map.keySet();

        System.out.println(keys.size());
        for(Integer k : keys)
        {
            Assertions.assertEquals(map.get(k).build().toString(), prof.forStation(k).toString());
        }

        Assertions.assertAll(
                ()-> Assertions.assertEquals(date, prof.date()),
                ()-> Assertions.assertEquals(arrStationID,prof.arrStationId()),
                ()-> Assertions.assertEquals(fileTimeTable, prof.timeTable())
        );

    }

    @Test
    void ProfileTestBuilderOnTrivialInputs() throws IOException {
        Path path = Path.of("timetable");
        TimeTable fileTimeTable = FileTimeTable.in(path);
        LocalDate date = LocalDate.now();
        int arrStationID = 0x5E6B;//24171 Otelfingen

        Profile.Builder profileBuilder = new Profile.Builder(fileTimeTable, date, arrStationID);

        Assertions.assertDoesNotThrow(profileBuilder::build);
    }
}
