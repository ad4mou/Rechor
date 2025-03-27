package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import ch.epfl.rechor.timetable.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Date;
import java.util.HexFormat;
import java.util.List;

/**
 * A journey is a public and immutable record that represents a journey containing multiple legs.
 *
 * @author Louis Daffaud (392694)
 */
public class LouFileTimeTableTest {

    private final HexFormat hexFormat = HexFormat.ofDelimiter(" ");

    @Test
    void FileTimeTableTestConstructorAndAccessors() {
        Path path = Path.of("timetable");


        List<String> stringTable = List.of("1", "70", "Anet", "Ins","Lausanne","Losanna", "Palézieux");


        byte[] bytesS = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
        Stations stations = new BufferedStations(stringTable, ByteBuffer.wrap(bytesS));

        byte[] bytesSA = hexFormat.parseHex("00 05 00 04 00 02 00 03");
        StationAliases stationAliases = new BufferedStationAliases(stringTable,ByteBuffer.wrap(bytesSA) );

        byte[] bytesP = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 00 00 01");
        Platforms platforms = new BufferedPlatforms(stringTable, ByteBuffer.wrap(bytesP));

        byte[] bytesR = hexFormat.parseHex("00 05 00 04 00 02");
        Routes routes = new BufferedRoutes(stringTable, ByteBuffer.wrap(bytesR));

        byte[] bytesT = hexFormat.parseHex("00 05 00 04 00 02 00 03 34 56");
        Transfers transfers = new BufferedTransfers(ByteBuffer.wrap(bytesT));

        FileTimeTable filetimeTable = new FileTimeTable(path, stringTable, stations, stationAliases, platforms, routes, transfers);

        Assertions.assertAll(
                ()-> Assertions.assertEquals(path, filetimeTable.directory()),
                ()-> Assertions.assertEquals(stringTable, filetimeTable.stringTable()),
                ()-> Assertions.assertEquals(stations, filetimeTable.stations()),
                ()-> Assertions.assertEquals(stationAliases, filetimeTable.stationAliases()),
                ()-> Assertions.assertEquals(platforms, filetimeTable.platforms()),
                ()-> Assertions.assertEquals(routes, filetimeTable.routes()),
                ()-> Assertions.assertEquals(transfers, filetimeTable.transfers())

        );
    }

    @Test
    void FileTimeTableTestMethodIn () throws IOException {
        Path path = Path.of("timetable");

        TimeTable fileTimeTable = FileTimeTable.in(path);
        TimeTable fileTimeTable2 = FileTimeTable.in(path);

        Stations stations1 = fileTimeTable.stations();
        Stations stations2 = fileTimeTable2.stations();

        StationAliases stationAliases1 = fileTimeTable.stationAliases();
        StationAliases stationAliases2 = fileTimeTable2.stationAliases();

        Platforms platforms1 = fileTimeTable.platforms();
        Platforms platforms2 = fileTimeTable2.platforms();

        Routes routes1 = fileTimeTable.routes();
        Routes routes2 = fileTimeTable2.routes();

        Transfers transfers1 = fileTimeTable.transfers();
        Transfers transfers2 = fileTimeTable2.transfers();

        for (int i = 0; i < fileTimeTable.stations().size(); i++) {
            Assertions.assertEquals(stations1.latitude(i),stations2.latitude(i));
            Assertions.assertEquals(stations1.longitude(i),stations2.longitude(i));
            Assertions.assertEquals(stations1.name(i),stations2.name(i));

            Assertions.assertEquals(transfers1.arrivingAt(i),transfers2.arrivingAt(i));
        }

        for (int i = 0; i < fileTimeTable.stationAliases().size()-1; i++) {
            Assertions.assertEquals(stationAliases1.stationName(i),stationAliases2.stationName(i));
            Assertions.assertEquals(stationAliases1.alias(i),stationAliases2.alias(i));
        }

        for (int i = 0; i < fileTimeTable.platforms().size(); i++) {
            Assertions.assertEquals(platforms1.name(i),platforms2.name(i));
            Assertions.assertEquals(platforms1.stationId(i),platforms2.stationId(i));
        }

        for (int i = 0; i < fileTimeTable.routes().size(); i++) {
            Assertions.assertEquals(routes1.name(i),routes2.name(i));
            Assertions.assertEquals(routes1.vehicle(i),routes2.vehicle(i));
        }

        System.out.println(fileTimeTable.transfers().size());
        for (int i = 0; i < fileTimeTable.transfers().size(); i++) {
            Assertions.assertEquals(transfers1.minutes(i),transfers2.minutes(i));
            Assertions.assertEquals(transfers1.depStationId(i),transfers2.depStationId(i));
        }

        for (int j = 17; j < 23; j++) {
            LocalDate date = LocalDate.of(2025, 3, j);

            Connections connec1 = fileTimeTable.connectionsFor(date);
            Connections connec2 = fileTimeTable2.connectionsFor(date);

            for (int i = 0; i < connec1.size(); i++) {
                Assertions.assertEquals(connec1.arrMins(i), connec2.arrMins(i));
                Assertions.assertEquals(connec1.nextConnectionId(i), connec2.nextConnectionId(i));
                Assertions.assertEquals(connec1.depMins(i), connec2.depMins(i));
                Assertions.assertEquals(connec1.tripId(i), connec2.tripId(i));
                Assertions.assertEquals(connec1.arrStopId(i), connec2.arrStopId(i));
                Assertions.assertEquals(connec1.depStopId(i), connec2.depStopId(i));
            }

            Trips trips1 = fileTimeTable.tripsFor(date);
            Trips trips2 = fileTimeTable2.tripsFor(date);

            for (int i = 0; i < trips1.size(); i++) {
                Assertions.assertEquals(trips1.destination(i),trips2.destination(i));
                Assertions.assertEquals(trips1.routeId(i), trips2.routeId(i));
            }
        }
    }


    @Test
    void FileTimeTableTestAccessorsOnNonTriviaInput() throws IOException {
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

        Stations station = filetimeTable.stations();
        StationAliases SA = filetimeTable.stationAliases();
        Platforms Plat = filetimeTable.platforms();
        Routes route = filetimeTable.routes();
        Transfers tran = filetimeTable.transfers();

        Assertions.assertAll(
                ()-> Assertions.assertEquals("Ollon VD, bif. rte d'Antagnes", station.name(0)),
                ()-> Assertions.assertEquals(79088148 * StrictMath.scalb((double)360,-32),station.longitude(0)),
                ()-> Assertions.assertEquals(554966945 * StrictMath.scalb((double)360,-32),station.latitude(0)),

                ()-> Assertions.assertEquals("Olten", SA.stationName(0)),
                ()-> Assertions.assertEquals("Olten Hammer", SA.alias(0)),

                ()-> Assertions.assertEquals("Olten", SA.stationName(0)),
                ()-> Assertions.assertEquals("Olten Hammer", SA.alias(0)),

                () -> Assertions.assertEquals("Ütige", Plat.name(0)),
                () -> Assertions.assertEquals("Olten Hammer", Plat.name(1)),
                () -> Assertions.assertEquals(23920, Plat.stationId(0)),
                () -> Assertions.assertEquals(23919, Plat.stationId(1)),

                () -> Assertions.assertEquals("Orschweier", route.name(0)),
                () -> Assertions.assertEquals(Vehicle.TRAM, route.vehicle(0)),

                () -> Assertions.assertEquals(16, tran.minutes(0))
        );
    }
}