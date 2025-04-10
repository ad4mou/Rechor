package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;

import static org.junit.jupiter.api.Assertions.*;

class AdRouterTest {

    //example etape 1
    @Test
    void profil1eWorks() throws IOException {

        TimeTable TT = FileTimeTable.in(Path.of("timetable"));
        Router router = new Router(TT);
        Profile profile = router.profile(LocalDate.of(2025, 3, 18), 11486);
        System.out.println(TT.stations().name(7872));
        ParetoFront front = profile.forStation(7872);
        System.out.println(front.toString());

    }

}