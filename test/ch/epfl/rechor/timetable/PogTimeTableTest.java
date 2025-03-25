package ch.epfl.rechor.timetable;

import org.junit.jupiter.api.Test;


import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import java.time.LocalDate;

class PogStations implements Stations {

    @Override
    public String name(int id) {
        if (id >= size() || id < 0) {
            throw new IndexOutOfBoundsException();
        }
        return "";
    }

    @Override
    public double longitude(int id) {
        if (id >= size() || id < 0) {
            throw new IndexOutOfBoundsException();
        }
        return 0;
    }

    @Override
    public double latitude(int id) {
        if (id >= size() || id < 0) {
            throw new IndexOutOfBoundsException();
        }
        return 0;
    }

    @Override
    public int size() {
        return 1000;
    }
}

class PogPlatforms implements Platforms {

    @Override
    public String name(int id) {
        if (id >= size() || id < 0) {
            throw new IndexOutOfBoundsException();
        }

        return "whatever" + id;
    }

    @Override
    public int stationId(int id) {
        if (id >= size() || id < 0) {
            throw new IndexOutOfBoundsException();
        }
        return id + 69;
    }

    @Override
    public int size() {
        return 2000;
    }
}

class PogTimeTable implements TimeTable {
    private final Stations s = new PogStations();
    private final Platforms p = new PogPlatforms();


    @Override
    public Stations stations() {
        return s;
    }

    @Override
    public StationAliases stationAliases() {
        return null;
    }

    @Override
    public Platforms platforms() {
        return p;
    }

    @Override
    public Routes routes() {
        return null;
    }

    @Override
    public Transfers transfers() {
        return null;
    }

    @Override
    public Trips tripsFor(LocalDate date) {
        return null;
    }

    @Override
    public Connections connectionsFor(LocalDate date) {
        return null;
    }
}

public class PogTimeTableTest {
    @Test
    void TimeTableIsStationIdWorks() {
        TimeTable tt = new PogTimeTable();

        assertAll(
                () -> assertTrue(tt.isStationId(500)),
                () -> assertFalse(tt.isStationId(1700)),
                () -> assertTrue(tt.isStationId(999)),
                () -> assertFalse(tt.isStationId(1000)),
                () -> assertTrue(tt.isStationId(0)),
                () -> assertFalse(tt.isStationId(2999)),
                () -> assertFalse(tt.isStationId(-1)),
                () -> assertFalse(tt.isStationId(3000)),
                () -> assertFalse(tt.isStationId(5000))
        );
    }

    @Test
    void TimeTableIsPlatformIdWorks() {
        TimeTable tt = new PogTimeTable();

        assertAll(
                () -> assertFalse(tt.isPlatformId(500)),
                () -> assertTrue(tt.isPlatformId(1700)),
                () -> assertFalse(tt.isPlatformId(999)),
                () -> assertTrue(tt.isPlatformId(1000)),
                () -> assertFalse(tt.isPlatformId(0)),
                () -> assertTrue(tt.isPlatformId(2999)),
                () -> assertFalse(tt.isPlatformId(-1)),
                () -> assertFalse(tt.isPlatformId(3000)),
                () -> assertFalse(tt.isPlatformId(5000))
        );
    }

    @Test
    void TimeTableStationIdWorks() {
        TimeTable tt = new PogTimeTable();

        assertAll(
                () -> assertEquals(0, tt.stationId(0)),
                () -> assertEquals(500, tt.stationId(500)),
                () -> assertEquals(999, tt.stationId(999)),
                () -> assertEquals(69, tt.stationId(1000)),
                () -> assertEquals(700 + 69, tt.stationId(1700)),
                () -> assertEquals(1999 + 69, tt.stationId(2999)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> tt.stationId(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> tt.stationId(3000)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> tt.stationId(5000))
        );
    }

    @Test
    void TimeTablePlatformNameWorks() {
        TimeTable tt = new PogTimeTable();

        assertAll(
                () -> assertNull(tt.platformName(0)),
                () -> assertNull(tt.platformName(500)),
                () -> assertNull(tt.platformName(999)),
                () -> assertEquals("whatever0", tt.platformName(1000)),
                () -> assertEquals("whatever700", tt.platformName(1700)),
                () -> assertEquals("whatever1930", tt.platformName(2930)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> tt.stationId(-1)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> tt.stationId(3000)),
                () -> assertThrows(IndexOutOfBoundsException.class, () -> tt.stationId(5000))
        );
    }
}
