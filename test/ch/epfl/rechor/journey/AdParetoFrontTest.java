package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.aggregator.AggregateWith;

import static org.junit.jupiter.api.Assertions.*;

class AdParetoFrontTest {


    //ex 2.2 et 2.4
    @Test
    void ParetoFrontWorksWithoutDepMins() {
        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(8 * 60, 3, 0xA7F32CF1);
        front.add(8 * 60, 4, 0xA7F32CF1);
        front.add(8 * 60 + 1, 2, 0xA7F32CF1);
        front.add(8 * 60 + 2, 1, 0xA7F32CF1);
        front.add(8 * 60 + 3, 0, 0xA7F32CF1);
        front.add(8 * 60 + 4, 1, 0xA7F32CF1);
        // { (8h00, 3), (8h00, 4), (8h01, 2), (8h02, 1), (8h03, 0), (8h04, 1)}

        assertEquals("ParetoFront {(8h00, 3), (8h01, 2), (8h02, 1), (8h03, 0)}", front.toString());


    }

    //ex 2.2 et 2.4
    @Test
    void ParetoFrontWorksManyCriteria() {
        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(12 * 60, 0, 0xFFFFFFFF);
        front.add(23 * 60 + 13, 0, 0x00000000);
        front.add(6 * 60 + 12, 8, 0x7812CAB3);
        front.add(7 * 60 + 59, 10, 0x22222222);
        front.add(7 * 60 + 59, 1, 0xB21AFC34);
        front.add(8 * 60, 3, 0xA7F32CF1);
        front.add(8 * 60, 4, 0xA7F32CF1);
        front.add(8 * 60 + 1, 2, 0xA7F32CF1);
        front.add(8 * 60 + 2, 1, 0xA7F32CF1);
        front.add(8 * 60 + 3, 0, 0xA7F32CF1);
        front.add(8 * 60 + 4, 1, 0xA7F32CF1);
        // { (12h00, 0), (23h13, 0), (6h12, 8), (7h59, 10), (7h59, 1), (8h00, 3), (8h00, 4), (8h01, 2), (8h02, 1), (8h03, 0), (8h04, 1)}


        assertEquals("ParetoFront {(6h12, 8), (7h59, 1), (8h03, 0)}", front.toString());


    }

    @Test
    void ParetoFrontWithNegativeTimes() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(-68, 2, 0xFFFF0000);
        front.add(-200, 3, 0xFFAC3201);
        front.add(22 * 60 + 48, 1, 0xFFFF0000);

        assertEquals("ParetoFront {(20h40[J-1], 3), (22h52[J-1], 2), (22h48, 1)}", front.toString());

    }


    @Test
    void addWorksWithNextDayHours() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(37 * 60, 0, 0xFF982034);
        front.add(36 * 60 + 58, 1, 0x00123203);
        front.add(36 * 60 + 59, 1, 0x00000000);
        front.add(10 * 60, 3, 0x11111111);
        front.add(15 * 60, 2, 0xFFFFFFFF);


        assertEquals("ParetoFront {(10h00, 3), (15h00, 2), (12h58[J+1], 1), (13h00[J+1], 0)}", front.build().toString());
    }

    @Test
    void addHasCorrectLexicographicOrderForDepMins() {
        // 21h[J-1], 8h, 12h, 18h, 00h02[J+1],


        ParetoFront.Builder front = new ParetoFront.Builder();

        //Test of the hours in order
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(24 * 60 + 2, 4, 0x12345678), 24 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(14 * 60 + 41, 2, 0x12345678), 12 * 60 + 8));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(-120, 0, 0x12345678), -180));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(9 * 60 + 30, 1, 0x12345678), 8 * 60 + 1));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(29 * 60 + 49, 5, 0x12345678), 29 * 60 + 22));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(20 * 60 + 58, 3, 0x12345678), 18 * 60));


        //The DepHours should be in Decreasing order
        assertEquals("ParetoFront {(5h22[J+1], 5h49[J+1], 5), (0h00[J+1], 0h02[J+1], 4), (18h00, 20h58, 3), (12h08, 14h41, 2), (8h01, 9h30, 1), (21h00[J-1], 22h00[J-1], 0)}", front.build().toString());

    }

    @Test
    void addHasCorrectLexicographicOrderForArrMins() {
        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(12 * 60, 2, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(17 * 60 + 12, 1, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 3, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8, 4, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(34 * 60 + 16, 0, 0x12345678), 8 * 60));

        assertEquals("ParetoFront {(8h00, 0h08, 4), (8h00, 8h30, 3), (8h00, 12h00, 2), (8h00, 17h12, 1), (8h00, 10h16[J+1], 0)}", front.build().toString());


    }

    @Test
    void addHasCorrectLexicographicOrderForChanges() {
        //it should not be possible to an order based on the changes so let's verify that

        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 0, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 2, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 12, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 1, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 6, 0x12345678), 8 * 60));


        assertEquals("ParetoFront {(8h00, 8h30, 0)}", front.build().toString());
    }

    @Test
    void addHasCorrectLexicographicOrder() {
        //Let's see with MANY criteria

        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(24 * 60 + 2, 4, 0x12345678), 24 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(14 * 60 + 41, 2, 0x12345678), 12 * 60 + 8));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(-120, 0, 0x12345678), -180));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(9 * 60 + 30, 1, 0x12345678), 8 * 60 + 1));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(29 * 60 + 49, 5, 0x12345678), 29 * 60 + 22));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(34 * 60 + 16, 0, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(20 * 60 + 58, 3, 0x12345678), 18 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(12 * 60, 2, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 1, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(17 * 60 + 12, 1, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 3, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8, 4, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 0, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 2, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 12, 0x12345678), 8 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 30, 6, 0x12345678), 8 * 60));
        //(0h00[J+1], 0h02[J+1], 4), (12h08, 14h41, 2), (21h00[J-1], 22h00[J-1], 0), (8h01, 9h30, 1), (5h22[J+1], 5h49[J+1], 5),
        // (8h00, 10h16[J+1], 0), (18h00, 20h58, 3), (8h00, 12h00, 2), (8h00, 8h30, 0), (8h00, 17h12, 1), (8h00, 8h30, 3), (8h00, 0h08, 4),
        //(8h00, 8h30, 2), (8h00, 8h30, 2), (8h00, 8h30, 12), (8h00, 8h30, 6)

        //-> (8h00, 8h30, 0), (5h22[J+1], 5h49[J+1], 5), (0h00[J+1], 0h02[J+1], 4), (12h08, 14h41, 2), (21h00[J-1], 22h00[J-1], 0)
        //(18h00, 20h58, 3), (8h00, 0h08, 4), (8h01, 9h30, 1)



        assertEquals("ParetoFront {(5h22[J+1], 5h49[J+1], 5), (0h00[J+1], 0h02[J+1], 4), (18h00, 20h58, 3), (12h08, 14h41, 2)," +
                        " (8h01, 9h30, 1), (8h00, 0h08, 4), (8h00, 8h30, 0), (21h00[J-1], 22h00[J-1], 0)}"


                , front.build().toString());

    }

    @Test
    void FrontThrowsException(){

        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(24 * 60 + 2, 4, 0x12345678), 24 * 60));

        assertThrows(IllegalArgumentException.class, () ->{
            front.add(10 * 60, 3, 0x11111111);
        });
    }

    @Test
    void getWorksWithNonTrivialFront(){

        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(24 * 60 + 2, 4, 0x12345678), 24 * 60));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(14 * 60 + 41, 2, 0x12345678), 12 * 60 + 8));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(-120, 0, 0x12345678), -180));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(9 * 60 + 30, 1, 0x12345678), 8 * 60 + 1));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(29 * 60 + 49, 5, 0x12345678), 29 * 60 + 22));
        front.add(PackedCriteria.withDepMins(PackedCriteria.pack(20 * 60 + 58, 3, 0x12345678), 18 * 60));

        assertEquals( 0x61BA308212345678L, front.build().get(14*60+41, 2));

    }

    @Test
    void fullyDominatesWithEmptyBuilders(){

        ParetoFront.Builder front1 = new ParetoFront.Builder();
        ParetoFront.Builder front2 = new ParetoFront.Builder();

        assertTrue(front1.fullyDominates(front2, 8*60));

        front2.add(8*60+30, 3, 0x12345678);
        assertFalse(front1.fullyDominates(front2, 8*60));

    }


}