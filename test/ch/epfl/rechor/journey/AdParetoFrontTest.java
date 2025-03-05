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

        //assertEquals("ParetoFront {(8h00, 3), (8h01, 2), (8h02, 1), (8h03, 0)}",   front.toString());
        assertEquals("ParetoFront {(Arrival: 8h00, Changes: 3),(Arrival: 8h01, Changes: 2),(Arrival: 8h02, Changes: 1),(Arrival: 8h03, Changes: 0)}",   front.toString());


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



        //Probleme: le tri se fait mal car il garde (12h00, 0)
        //assertEquals("ParetoFront {(6h12, 8), (7h59, 1), (8h03, 0)}",   front.toString());
        assertEquals("ParetoFront {(Arrival: 6h12, Changes: 8),(Arrival: 7h59, Changes: 1),(Arrival: 8h03, Changes: 0)}",   front.toString());


    }

    @Test
    void ParetoFrontWithNegativeTimes(){
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(-68, 2, 0xFFFF0000);
        front.add(-200, 3, 0xFFAC3201);
        front.add(22*60+48, 1, 0xFFFF0000);

        assertEquals("ParetoFront {(Arrival: 20h40, Changes: 3),(Arrival: 22h52, Changes: 3),(Arrival: 21h48, Changes: 1 )}", front.toString());

    }




}