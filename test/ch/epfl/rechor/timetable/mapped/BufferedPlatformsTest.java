package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BufferedPlatformsTest {
    // 2.6.2 orgin test
    public List a = List.of("1","70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");
    HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    byte[] bytes = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 00 00 01");
    ByteBuffer b = ByteBuffer.wrap(bytes);

    public List z = List.of("A","B","C","D","Paris","Marseille","Lille","Lyon","New York","Paname","NY","Parigi");
    HexFormat hexFormat2 = HexFormat.ofDelimiter(" ");
    byte[] bytes2 = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 02 00 02");
    ByteBuffer y = ByteBuffer.wrap(bytes2);


    @Test
    void V2name() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("1",c.name(0));
    }
    @Test
    void V2name2() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("70",c.name(1));
    }
    @Test
    void V2name3() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("1",c.name(2));
    }

    @Test
    void V2stationId() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(0,c.stationId(0));
    }
    @Test
    void V2stationId2() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(0,c.stationId(1));
    }

    @Test
    void V2stationId3() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(1,c.stationId(2));
    }

    @Test
    void V2size() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(3,c.size());
    }


    @Test
    void name() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals("A",c.name(0));
    }
    @Test
    void name2() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals("B",c.name(1));
    }
    @Test
    void name3() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals("C",c.name(2));
    }

    @Test
    void stationId() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals(0,c.stationId(0));
    }
    @Test
    void stationId2() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals(0,c.stationId(1));
    }

    @Test
    void stationId3() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals(2,c.stationId(2));
    }

    @Test
    void size() {
        BufferedPlatforms c = new BufferedPlatforms(z,y);
        assertEquals(3,c.size());
    }

    @Test
    void size2() {
        List u = List.of("A","B","C","D","Paris","Marseille","Lille","Lyon","New York","Paname","NY","Parigi");
        HexFormat hexFormat2 = HexFormat.ofDelimiter(" ");
        byte[] bytes2 = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 02 00 02 00 01 00 01 00 02 00 01");
        ByteBuffer y = ByteBuffer.wrap(bytes2);
        BufferedPlatforms c = new BufferedPlatforms(u,y);
        assertEquals(5,c.size());
    }

}