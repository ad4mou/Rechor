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

    @Test
    void name() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("1",c.name(0));
    }
    @Test
    void name2() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("70",c.name(1));
    }
    @Test
    void name3() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals("1",c.name(2));
    }

    @Test
    void stationId() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(0,c.stationId(0));
    }
    @Test
    void stationId2() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(0,c.stationId(1));
    }

    @Test
    void stationId3() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(1,c.stationId(2));
    }

    @Test
    void size() {
        BufferedPlatforms c = new BufferedPlatforms(a,b);
        assertEquals(3,c.size());
    }
}