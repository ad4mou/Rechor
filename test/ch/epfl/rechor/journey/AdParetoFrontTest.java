package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdParetoFrontTest {


    //ex 2.2 et 2.4
    @Test
    void ParetoFrontWorksWithoutDepMins(){
        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(8*60, 3, 0xA7F32CF1);
        front.add(8*60, 4, 0xA7F32CF1 );
        front.add(8*60 +1 , 2, 0xA7F32CF1 );
        front.add(8*60 + 2, 1, 0xA7F32CF1 );
        front.add(8*60 + 3, 0, 0xA7F32CF1 );
        front.add(8*60 + 4, 1, 0xA7F32CF1 );
        // { (8h00, 3), (8h00, 4), (8h01, 2), (8h02, 1), (8h03, 0), (8h04, 1)}

        assertEquals("ParetoFront {(8h00, 3), (8h01, 2), (8h02, 1), (8h03, 0)}",   front.toString());


    }

    //ex 2.2 et 2.4
    @Test
    void ParetoFrontWorksManyCriteria(){
        ParetoFront.Builder front = new ParetoFront.Builder();

        front.add(12*60, 0,   0xFFFFFFFF);
        front.add(23*60+13, 0, 0x00000000 );
        front.add(6*60+12, 8, 0x7812CAB3);
        front.add(7*60+59, 10, 0x22222222);
        front.add(7*60+59, 1, 0xB21AFC34);
        front.add(8*60, 3, 0xA7F32CF1);
        front.add(8*60, 4, 0xA7F32CF1 );
        front.add(8*60 +1 , 2, 0xA7F32CF1 );
        front.add(8*60 + 2, 1, 0xA7F32CF1 );
        front.add(8*60 + 3, 0, 0xA7F32CF1 );
        front.add(8*60 + 4, 1, 0xA7F32CF1 );
        // { (12h00, 0), (23h13, 0), (6h12, 8), (7h59, 10), (7h59, 1), (8h00, 3), (8h00, 4), (8h01, 2), (8h02, 1), (8h03, 0), (8h04, 1)}


        assertEquals("ParetoFront {(6h12, 8), (7h59, 1), (8h03, 0)}",   front.toString());


    }

    @Test
    void ParetoFrontWithNegativeTimes(){
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(-68, 2, 0xFFFF0000);
        front.add(-200, 3, 0xFFAC3201);
        front.add(22*60+48, 1, 0xFFFF0000);

        assertEquals("ParetoFront {(20h40[J-1] , 3), (22h52[J-1] , 2), (22h48, 1)}", front.toString());

    }


    @Test
    void addWorksWithNextDayHours(){
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(37*60, 0, 0xFF982034);
        front.add(36*60+58, 1, 0x00123203);
        front.add(36*60+59, 1, 0x00000000);
        front.add(10*60, 3, 0x11111111 );
        front.add(15*60, 2, 0xFFFFFFFF);


        assertEquals("ParetoFront {(10h00, 3), (15h00, 2), (12h58[J+1] , 1), (13h00[J+1] , 0)}", front.build().toString());



    }



}