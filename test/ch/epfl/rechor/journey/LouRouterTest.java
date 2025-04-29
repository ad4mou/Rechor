package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.NoSuchElementException;

import static ch.epfl.rechor.FormatterFr.formatLeg;
import static ch.epfl.rechor.journey.JourneyExtractor.journeys;

public class LouRouterTest {
    static int stationId(Stations stations, String stationName) {
        for (int i=0; i<stations.size(); ++i){
            if (stations.name(i).equals(stationName)) return i;
        }
        throw new NoSuchElementException();
    }

    public static void main(String[] args) throws IOException {
        long tStart = System.nanoTime();

        TimeTable timeTable = new CachedTimeTable(FileTimeTable.in(Path.of("timetable-14")));
        Stations stations = timeTable.stations();
        LocalDate date = LocalDate.of(2025, Month.APRIL, 1);
        int depStationId = stationId(stations, "Ecublens VD, EPFL");
        int arrStationId = stationId(stations, "Gruyères");
        Router router = new Router(timeTable);
        Profile profile = router.profile(date, arrStationId);
        List<Journey> journeys = journeys(profile,depStationId);
        System.out.println("here");
        for (Journey j : journeys){
            System.out.println("here");
            for (Journey.Leg l : j.legs()){
                switch(l){
                    case Journey.Leg.Foot fl -> System.out.println(formatLeg(fl));
                    case Journey.Leg.Transport tl -> {
                        System.out.println(formatLeg(tl));
                        tl.intermediateStops().forEach(System.out::println);
                    }
                }
            }
        }

        double elapsed = (System.nanoTime() - tStart) * 1e-9;
        System.out.printf("Temps écoulé : %.3f s%n", elapsed);

        System.out.println("\n" + (journeys.size()));
    }
}