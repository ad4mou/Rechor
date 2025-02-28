package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParetoFrontTest {

    @Test
    void sizeOnEmpty() {
        ParetoFront l = ParetoFront.EMPTY;
        //assertEquals(0,l.size());

    }

    @Test
    void get() {
    }

    @Test
    void forEach() {
    }

    @Test
    void testToString() {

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
        n.add(0x0007_FBFF_FFFF_FFFFL);
        n.add(0x0007_FFFA_FFFF_FFFFL);
        n.add(0x0007_FEFE_FFFF_FFFFL);
        n.add(12,127,0xFFFF_FFFF);
        ParetoFront.Builder m = new ParetoFront.Builder();
        m.addAll(n);
        assertEquals(4,m.build().size());
    }


}