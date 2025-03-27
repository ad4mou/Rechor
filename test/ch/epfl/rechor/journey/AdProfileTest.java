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
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdProfileTest {
    private TimeTable t;
    private Profile pf;


    @BeforeEach
    void setUp() throws IOException {
        t = FileTimeTable.in(Path.of("timetable")); // faut pas mettre timetable en type sinon ca marche pas
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        pf = readProfile(t, date, 11486);
    }

    @Test
    void BuilderWorks() throws IOException {
        assertNotNull(pf);
    }

    @Test
    void constructorWorks() throws IOException {
        Profile pf = new Profile(FileTimeTable.in(Path.of("timetable")), LocalDate.now(), 7872,
                List.of( new ParetoFront.Builder().add(8*60, 3, 0xFFF12132).build()));


    }

    @Test
    void fullTest() throws IOException {
        Profile pf = new Profile(FileTimeTable.in(Path.of("timetable")),LocalDate.now(),872,
                List.of(new ParetoFront.Builder().add(8*60, 3, 0xFFF12132).build(),new ParetoFront.Builder().add(8*57, 1, 0xFFF12132).build()));
        assertNotNull(pf);
    }




    @Test
    void connectionsNotEmpty() {
        System.out.println(pf.connections().size());
        assertNotNull(pf.connections());
    }

    @Test
    void tripsNotEmpty() {
        assertNotNull(pf.trips());
        System.out.println(pf.trips().size());
    }

    @Test
    void forStation() {
        assertNotNull(pf.forStation(1));
    }

    @Test
    void stationFront() {
        //System.out.println(pf.stationFront());
    }

    @Test
    void stationFront2() {
        ParetoFront profile = pf.forStation(1);
        System.out.println(profile.toString());
    }

    @Test
    void forStationThrowsExceptionForInvalidIndex() {
        assertThrows(IllegalArgumentException.class, () -> pf.forStation(-1));
        assertThrows(IllegalArgumentException.class, () -> pf.forStation(100000000));
    }

    @Test
    void builderForStationThrowsExceptionForInvalidIndex() {
        LocalDate date = LocalDate.of(2025, 3, 18);
        Profile.Builder builder = new Profile.Builder(t, date, 11486);
        assertThrows(IndexOutOfBoundsException.class, () -> builder.forStation(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> builder.forStation(1000000000));
    }

    @Test
    void builderSetForStationThrowsExceptionForInvalidIndex() {
        LocalDate date = LocalDate.of(2025, 3, 18);
        Profile.Builder builder = new Profile.Builder(t, date, 11486);
        assertThrows(IndexOutOfBoundsException.class, () -> builder.setForStation(-1, new ParetoFront.Builder()));
        assertThrows(IndexOutOfBoundsException.class, () -> builder.setForStation(1000000000, new ParetoFront.Builder()));
    }

    @Test
    void builderForTripThrowsExceptionForInvalidIndex() {
        LocalDate date = LocalDate.of(2025, 3, 18);
        Profile.Builder builder = new Profile.Builder(t, date, 11486);
        assertThrows(IndexOutOfBoundsException.class, () -> builder.forTrip(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> builder.forTrip(1000000000));
    }

    @Test
    void builderSetForTripThrowsExceptionForInvalidIndex() {
        LocalDate date = LocalDate.of(2025, 3, 18);
        Profile.Builder builder = new Profile.Builder(t, date, 11486);
        assertThrows(IndexOutOfBoundsException.class, () -> builder.setForTrip(-1, new ParetoFront.Builder()));
        assertThrows(IndexOutOfBoundsException.class, () -> builder.setForTrip(1000000000, new ParetoFront.Builder()));
    }


    Profile readProfile(TimeTable timeTable,
                        LocalDate date,
                        int arrStationId) throws IOException {
        Path path = Path.of("timetable/profile_" + date + "_" + arrStationId + ".txt");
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
}
