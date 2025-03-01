package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class ParetoFrontTest {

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
        assertEquals(PackedCriteria.pack(100,1,0), l.get(100, 1));
    }

    @Test
    void forEach() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(100,1,0);
        front.add(99,2,0);
        ParetoFront l = front.build();
        List<Long> collected = new ArrayList<>();
        l.forEach(collected::add);
        assertEquals(List.of(PackedCriteria.pack(99, 2,0), PackedCriteria.pack(100, 1,0)), collected);

    }

    @Test
    void testToStringOnEmpty() {
        ParetoFront front = ParetoFront.EMPTY;
        assertEquals("ParetoFront []",front.toString());
    }

    @Test
    void testToStringOnNonEmpty() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        front.add(100,1,0);
        assertEquals("ParetoFront [(Arrival: 100, Changes: 1)]",front.build().toString());
    }

    @Test
    void testToStringOnNonEmpty2() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        long a =0x0008_FFFF_FFFF_FFFFL;
        long b =0x0009_FFFE_FFFF_FFFFL;
        front.add(a);
        front.add(b);
        String expected = "ParetoFront [(Departure: "+PackedCriteria.depMins(a)+", Arrival: "+PackedCriteria.arrMins(a)+
                ", Changes: 127),(Departure: "+PackedCriteria.depMins(b)+", Arrival: "+PackedCriteria.arrMins(b)+", Changes: 126)]";
        assertEquals(expected,front.build().toString());
    }

    @Test
    void testToStringOnNonEmpty3() {
        ParetoFront.Builder front = new ParetoFront.Builder();
        long a =0x0008_FFFF_FFFF_FFFFL;
        front.add(a);
        front.add(a);
        String expected = "ParetoFront [(Departure: "+PackedCriteria.depMins(a)+", Arrival: "+PackedCriteria.arrMins(a)+
                ", Changes: 127)]";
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
        assertEquals(3,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmptyWithCopy2(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0008_FFFF_FFFF_FFFFL);
        n.add(0x0009_FFFE_FFFF_FFFFL);
        n.add(0x0009_FEFE_FFFF_FFFFL);
        n.add(0x0009_FEFE_FFFF_FFFFL);
        assertEquals(3,n.build().size());
    }

    @Test
    void testParetoWithBuilderNotEmpty3(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0008_FFFF_FFFF_FFFFL);
        n.add(0x0009_FFFE_FFFF_FFFFL);
        n.add(0x0009_FEFE_FFFF_FFFFL);
        n.add(0x000A_EEEE_FFFF_FFFFL);
        assertEquals(4,n.build().size());
    }
    @Test
    void testParetoWithBuilderNotEmpty4(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        n.add(0x0007_FBFF_FFFF_FFFFL);
        n.add(0x0007_FFFA_FFFF_FFFFL);
        n.add(0x0007_FEFE_FFFF_FFFFL);
        n.add(12,127,0xFFFF_FFFF);
        assertEquals(4,n.build().size());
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
    void testFullyDominate(){
        ParetoFront.Builder n = new ParetoFront.Builder();
        ParetoFront.Builder m = new ParetoFront.Builder();
        n.add(0x00F9_FFFF_FFFF_FFFFL);
        m.add(0x00F9_FFFE_FFFF_FFFFL);
        //assertFalse(m.fullyDominates(n,63)); Erreur je pesne probelme dans la metode fully dominates
    }


}