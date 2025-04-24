package ch.epfl.rechor;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class AdJsonTest {


    //No need to test much, the code is very simple
    @Test
    void JStringWorks() throws IOException {

        FileTimeTable TT = (FileTimeTable) FileTimeTable.in(Path.of("timetable-17"));
        List<String> s = TT.stringTable();

        for (String string : s) {
            assertEquals("\"" + string + "\"", new Json.JString(string).toString());
        }
    }

    @Test
    void JNumberWorks() {
        Random r = new Random();
        Json.JNumber n;
        double a;
        for (int i = 0; i < 100; i++) {
            a = r.nextDouble();
            n = new Json.JNumber(a);
            //ca doit vrm etre String.valueOf ???
            assertEquals(String.valueOf(a), n.toString());

        }
    }

    @Test
    void JArrayWorks() {
        Random r = new Random();
        Json.JNumber n;
        double a;
        List<Json> l = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            a = r.nextDouble();
            n = new Json.JNumber(a);
            l.add(n);
        }
        Json.JArray array = new Json.JArray(l);
//        System.out.println(array.toString());

        List<Double> first = List.of(6.62909, 46.51679);
        List<Double> second = List.of(6.83787, 46.54276);
        List<Double> third = List.of(6.91181, 46.69351);
        List<Double> fourth = List.of(7.15105, 46.80315);

        List<List<Double>> list = List.of(first, second, third, fourth);
        Json.JArray array2 = new Json.JArray(
                list.stream().map((List<Double> j) -> (Json) new Json.JArray(
                                j.stream()
                                        .map(d -> (Json) new Json.JNumber(d))
                                        .toList()))
                        .toList());


        assertEquals("[[6.62909,46.51679]," +
                                "[6.83787,46.54276]," +
                                "[6.91181,46.69351]," +
                                "[7.15105,46.80315]]", array2.toString());

    }
    


}