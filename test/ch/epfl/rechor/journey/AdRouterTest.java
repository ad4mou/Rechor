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
    void profileWorks() throws IOException {

        TimeTable TT = FileTimeTable.in(Path.of("timetableTest"));
        Router router = new Router(TT);
        Profile profile = router.profile(LocalDate.of(2025, 4, 1), 11486);
        ParetoFront front = profile.forStation(7872);
        System.out.println(front.toString());

    }

}