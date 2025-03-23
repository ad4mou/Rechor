package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdProfileTest {

    @Test
    void constructorWorks() throws IOException {
        Profile pf = new Profile(FileTimeTable.in(Path.of("timetable")), LocalDate.now(), 7872,
                List.of( new ParetoFront.Builder().add(8*60, 3, 0xFFF12132).build()));


    }


    @Test
    void connections() {
    }

    @Test
    void trips() {
    }

    @Test
    void forStation() {
    }

    @Test
    void timeTable() {
    }

    @Test
    void date() {
    }

    @Test
    void arrStationId() {
    }

    @Test
    void stationFront() {
    }
}