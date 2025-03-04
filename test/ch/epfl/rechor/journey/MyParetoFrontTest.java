package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static ch.epfl.rechor.journey.PackedCriteria.pack;
import static org.junit.jupiter.api.Assertions.*;

class MyParetoFrontTest {

    @Test
    void sizeOnEmpty() {
        ParetoFront front = ParetoFront.EMPTY;
        assertEquals(0, front.size());
    }


    @Test
    void getException() {
        ParetoFront front = ParetoFront.EMPTY;
        assertThrows(NoSuchElementException.class, () -> front.get(10, 2));
    }

    @Test
    void testGetValidElement() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(100,1,0);
        ParetoFront l = front.build();
        assertEquals(pack(100,1,0), l.get(100, 1));
    }

    @Test
    void forEach() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(100,1,0);
        front.add(99,2,0);
        ParetoFront l = front.build();
        List<Long> collected = new ArrayList<>();
        l.forEach(collected::add);
        assertEquals(List.of(pack(99, 2,0), pack(100, 1,0)), collected);

    }

    @Test
    void testToStringOnEmpty() {
        ParetoFront front = ParetoFront.EMPTY;
        assertEquals("ParetoFront {}",front.toString());
    }

    @Test
    void testToStringOnNonEmpty() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(100,1,0);
        assertEquals("ParetoFront {(Arrival: 1h40, Changes: 1)}",front.build().toString());
    }

    @Test
    void testToStringOnNonEmpty2() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        long a =0x0008_FFFF_FFFF_FFFFL;
        long b =0x0009_FFFE_FFFF_FFFFL;
        front.add(a);
        front.add(b);
        System.out.println(PackedCriteria.depMins(a));
        System.out.println(PackedCriteria.depMins(b));
        System.out.println(PackedCriteria.arrMins(a));
        System.out.println(PackedCriteria.arrMins(b));

        String expected = "ParetoFront {(Departure: 16h14, Arrival: 4h31, Changes: 127)," +
                "(Departure: 16h14, Arrival: 13h03, Changes: 126)}";
        assertEquals(expected,front.build().toString());
    }

    @Test
    void testToStringOnNonEmpty3() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        long a =0x0008_FFFF_FFFF_FFFFL;
        front.add(a);
        front.add(a);
        String expected = "ParetoFront {(Departure: 16h14, Arrival: 4h31, Changes: 127)}";
        assertEquals(expected,front.build().toString());
    }


    @Test
    void testParetoWithBuilderEmpty(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        assertTrue(n.isEmpty());
    }
    @Test
    void testParetoWithBuilderNotEmpty(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0008_FFFF_FFFF_FFFFL);
        n.add(0x0009_FFFE_FFFF_FFFFL);
        assertEquals(2,n.build().size());
    }
    @Test
    void testParetoWithBuilderNotEmptyWithCopy(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0008_FFFF_FFFF_FFFFL);
        n.add(0x0009_FFFE_FFFF_FFFFL);
        n.add(0x0009_FFFE_FFFF_FFFFL);
        assertEquals(2,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmpty2(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0008_FFFF_FFFF_FFFFL);
        n.add(0x0009_FFFE_FFFF_FFFFL);
        n.add(0x0009_FEFE_FFFF_FFFFL);
        assertEquals(2,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmptyWithCopy2(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0008_FFFF_FFFF_FFFFL);
        n.add(0x0009_FFFE_FFFF_FFFFL);
        n.add(0x0009_FEFE_FFFF_FFFFL);
        n.add(0x0009_FEFE_FFFF_FFFFL);
        assertEquals(2,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmpty3(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0008_FFFF_FFFF_FFFFL);
        n.add(0x0009_FFFE_FFFF_FFFFL);
        n.add(0x0009_FEFE_FFFF_FFFFL);
        n.add(0x000A_EEEE_FFFF_FFFFL);
        assertEquals(3,n.build().size());
    }
    @Test
    void testParetoWithBuilderNotEmpty4(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0007_FBFF_FFFF_FFFFL);
        n.add(0x0007_FFFA_FFFF_FFFFL);
        n.add(0x0007_FEFE_FFFF_FFFFL);
        n.add(12,127,0xFFFF_FFFF);
        assertEquals(3,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmpty5(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(1,126,0);
        n.add(2,125,4345);
        n.add(3,124,754423445);
        n.add(0,127,0xFFFF_FFFF);
        n.add(150,0,0);
        assertEquals(5,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmpty6(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(1,126,0);
        n.add(2,125,4345);
        n.add(3,124,754423445);
        n.add(0,127,0xFFFF_FFFF);
        n.add(100,100,0);
        n.add(100,100,0);
        n.add(3,124,754423445);
        n.add(3,124,0);
        assertEquals(5,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmpty7(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(PackedCriteria.withDepMins(pack(0,120,0), 6));
        n.add(PackedCriteria.withDepMins(pack(1000,0,6855), 5));
        n.add(PackedCriteria.withDepMins(pack(50,50,0), 4));
        n.add(PackedCriteria.withDepMins(pack(10,119,0), 3));
        n.add(PackedCriteria.withDepMins(pack(100,12,0), 2));
        n.add(PackedCriteria.withDepMins(pack(0,25,0), 1));
        n.add(PackedCriteria.withDepMins(pack(0,0,0), 0));
        assertEquals(7,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmpty8(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(PackedCriteria.withDepMins(pack(0,120,0), 6));
        n.add(PackedCriteria.withDepMins(pack(1000,0,6855), 5));
        n.add(PackedCriteria.withDepMins(pack(50,50,0), 4));
        n.add(PackedCriteria.withDepMins(pack(10,119,0), 3));
        n.add(PackedCriteria.withDepMins(pack(100,12,0), 2));
        n.add(PackedCriteria.withDepMins(pack(0,25,0), 1));
        n.add(PackedCriteria.withDepMins(pack(0,0,0), 0));
        n.add(PackedCriteria.withDepMins(pack(0,120,0), 6));
        n.add(PackedCriteria.withDepMins(pack(1000,0,6855), 5));
        n.add(PackedCriteria.withDepMins(pack(50,50,0), 4));
        n.add(PackedCriteria.withDepMins(pack(10,119,0), 3));
        n.add(PackedCriteria.withDepMins(pack(100,12,0), 2));
        n.add(PackedCriteria.withDepMins(pack(0,25,0), 1));
        n.add(PackedCriteria.withDepMins(pack(0,0,0), 0));
        n.add(PackedCriteria.withDepMins(pack(0,1,0), 1));

        assertEquals(7,n.build().size());
    }

    @Test
    void testParetoClear(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0007_FBFF_FFFF_FFFFL);
        n.add(0x0007_FFFA_FFFF_FFFFL);
        n.add(0x0007_FEFE_FFFF_FFFFL);
        n.add(12,127,0xFFFF_FFFF);
        n.clear();
        assertEquals(0,n.build().size());
    }

    @Test
    void testParetoAddAll(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(12,126,0xFFFF_FFFF);
        n.add(13,125,0xFFFF_FFFF);
        n.add(14,124,0xFFFF_FFFF);
        n.add(11,127,0xFFFF_FFFF);

        ParetoFront.Builder m = new ParetoFront.Builder();
        m.addAll(n);
        assertEquals(4,m.build().size());
    }

    @Test
    void testParetoAddAll2(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(1,126,0);
        n.add(2,125,4345);
        n.add(3,124,754423445);
        n.add(0,127,0xFFFF_FFFF);
        n.add(150,0,0);

        ParetoFront.Builder m = new ParetoFront.Builder();
        m.addAll(n);
        assertEquals(5,m.build().size());
    }

    @Test
    void testFullyDominate(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        ParetoFront.Builder m = new ParetoFront.Builder();
        n.add(0x00F9_FFFF_FFFF_FFFFL);
        m.add(0x00F9_FFFE_FFFF_FFFFL);
        assertTrue(m.fullyDominates(n,63));
    }

    @Test
    void testFullyDominateWithOnlyOneNotDominated(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        ParetoFront.Builder m = new ParetoFront.Builder();
        n.add(9*60,126,0);
        n.add(12*60,125,4345);
        n.add(10*60+10,124,754423445);
        n.add(8*60+59,127,0xFFFF_FFFF);
        n.add(8*30,12,0);
        m.add(PackedCriteria.withDepMins(pack(8*60+ 45,3,0), 8*60 + 3));
        m.add(PackedCriteria.withDepMins(pack(8* 60 + 48,4,0), 8*60));


        assertFalse(m.fullyDominates(n,7*60 + 59));
    }

    @Test
    void testFullyDominate3(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        ParetoFront.Builder m = new ParetoFront.Builder();
        n.add(1,126,0);
        n.add(2,125,4345);
        n.add(3,124,754423445);
        n.add(0,127,0xFFFF_FFFF);
        n.add(150,0,0);
        m.add(PackedCriteria.withDepMins(pack(0,0,0), 3));
        assertTrue(m.fullyDominates(n,2));
    }
    @Test
    void testFullyDominate4(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        ParetoFront.Builder m = new ParetoFront.Builder();
        n.add(60 + 30,3,0);
        n.add(60 + 32,5,4345);
        n.add(60 + 33,8,754423445);
        n.add(60 +20,10,0xFFFF_FFFF);
        n.add(2* 60,2,0);

        m.add(PackedCriteria.withDepMins(pack(60 + 10, 1, 4728), 61));
        assertTrue(m.fullyDominates(n,60));
    }


}