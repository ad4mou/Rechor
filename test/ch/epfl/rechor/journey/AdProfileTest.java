package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdProfileTest {
    private TimeTable t;
    private Profile testProf;
    Profile readProfile(TimeTable timeTable,
                        LocalDate date,
                        int arrStationId) throws IOException {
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

    @BeforeEach
    void setUp() throws IOException {
        t = FileTimeTable.in(Path.of("timetable"));
        testProf = readProfile(t, LocalDate.of(2025, 3, 18), 11486);
    }

    @Test
    void BuilderWorks() throws IOException {
        assertNotNull(testProf);
    }

    @Test
    void constructorWorks() throws IOException {
        Profile pf = new Profile(FileTimeTable.in(Path.of("timetable")), LocalDate.now(), 7872,
                List.of( new ParetoFront.Builder().add(8*60, 3, 0xFFF12132).build()));


    }


    @Test
    void connectionsNotEmpty() {
        System.out.println(testProf.connections().size());
        assertNotNull(testProf.connections());
    }

    @Test
    void tripsNotEmpty() {
        assertNotNull(testProf.trips());
    }

    @Test
    void forStation() {
        assertNotNull(testProf.forStation(1));
    }

    @Test
    void stationFront() {
        //System.out.println(testProf.stationFront());
    }

    @Test
    void stationFront2() {
        ParetoFront profile = testProf.forStation(1);
        System.out.println(profile.toString());
    }

    @Test
    void forStationThrowsExceptionForInvalidIndex() {
        assertThrows(IllegalArgumentException.class, () -> testProf.forStation(-1));
        assertThrows(IllegalArgumentException.class, () -> testProf.forStation(100000000));
    }

    @Test
    void builderForStationThrowsExceptionForInvalidIndex() {
        LocalDate date = LocalDate.of(2025, 3, 18);
        Profile.Builder builder = new Profile.Builder(t, date, 11486);
        assertThrows(IndexOutOfBoundsException.class, () -> builder.forStation(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> builder.forStation(1000000000));
    }
}