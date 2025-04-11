package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static java.nio.channels.FileChannel.MapMode.READ_ONLY;
import static java.nio.charset.StandardCharsets.ISO_8859_1;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * Represents the timetable of a public transport
 * @param directory      the path to the folder
 * @param stringTable    the table of strings
 * @param stations       the stations
 * @param stationAliases the aliases of the station
 * @param platforms      the platforms
 * @param routes         the different routes
 * @param transfers      all the transfers
 */
public record FileTimeTable(Path directory, List<String> stringTable, Stations stations,
                            StationAliases stationAliases, Platforms platforms, Routes routes,
                            Transfers transfers) implements TimeTable {

    /**
     * Loads a TimeTable from the specified directory
     * @param directory The path to the directory containing timetable data files
     * @return A TimeTable instance loaded with data from the specified directory
     * @throws IOException If an I/O error occurs while reading the files
     */
    public static TimeTable in(Path directory) throws IOException {
        Path strings = directory.resolve("strings.txt");

        List<String> stringTable = List.copyOf(Files.readAllLines(strings, ISO_8859_1));

        BufferedStations stations = new BufferedStations(stringTable,
                        getBuffer(directory, "stations.bin"));

        BufferedStationAliases stationsAliases = new BufferedStationAliases(stringTable,
                                    getBuffer(directory, "station-aliases.bin"));

        BufferedPlatforms platforms = new BufferedPlatforms(stringTable,
                            getBuffer(directory, "platforms.bin"));

        BufferedRoutes routes = new BufferedRoutes(stringTable,
                        getBuffer(directory, "routes.bin"));

        BufferedTransfers transfers = new BufferedTransfers(getBuffer(directory,
                                                        "transfers.bin"));
        System.out.println("transfers = " + transfers.size());
        System.out.println("stationsAliases = " + stationsAliases.size());
        System.out.println("platforms.size() = " + platforms.size());
        System.out.println("stations = " + stations.size());
        System.out.println("stringTable = " + stringTable.size());
        System.out.println("routes.size() = " + routes.size());

        return new FileTimeTable(directory, stringTable, stations, stationsAliases,
                                platforms, routes, transfers);

    }

    /**
     * @param directory the directory in which the file is
     * @param filename  the name of the file
     * @return a byteBuffer containing the bytes in the given file
     * @throws IOException if there is an input
     */
    private static ByteBuffer getBuffer(Path directory, String filename) throws IOException {
        ByteBuffer buffer;
        try (FileChannel file = FileChannel.open(directory.resolve(filename))) {
            buffer = file.map(READ_ONLY, 0, file.size());
        }
        return buffer;
    }

    /**
     * @param date the date for which active trips are requested.
     * @return the active trips on the given date.
     */
    @Override
    public Trips tripsFor(LocalDate date) {
        Path directoryOfTheDate = Path.of(directory + "/" + date.toString());
        BufferedTrips trips;
        try {
            trips = new BufferedTrips(stringTable, getBuffer(directoryOfTheDate,
                                                            "trips.bin"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.println(trips.size());
        return trips;
    }

    /**
     * @param date the date for which active connections are requested.
     * @return the active connections on the given date
     */
    @Override
    public Connections connectionsFor(LocalDate date) {
        Path directoryOfTheDate = Path.of(directory + "/" + date.toString());
        BufferedConnections connections;
        try {
            connections = new BufferedConnections(
                    getBuffer(directoryOfTheDate, "connections.bin"),
                    getBuffer(directoryOfTheDate, "connections-succ.bin"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.println(connections.size());

        return connections;
    }
}
