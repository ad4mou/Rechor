package OtherTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static ch.epfl.rechor.Bits32_24_8.*;

public class Bits32_24_8Test {

    /**
     * Bits32_24_8Test tests static methods from Bits32_24_8, especially pack unpack24 and unpack24
     *
     * @author Louis DAFFAUD (392694)
     */

    @Test
    void Bits32_24_8TestPackOnNonTrivialInPut(){
        int part8 = 123;
        int part24 = 8345678;

        int expectedOutput = 2136493691;

        Assertions.assertEquals(expectedOutput, pack(part24,part8));
    }

    @Test
    void Bits32_24_8TestPackOnNonTrivialInPut2(){
        int part8 = 87;
        int part24 = 111111;

        int expectedOutput = 28444503;

        Assertions.assertEquals(expectedOutput, pack(part24,part8));
    }

    @Test
    void Bits32_24_8TestPackOnTrivialInPut0(){
        int part8 = 0;
        int part24 = 0;

        int expectedOutput = 0;

        Assertions.assertEquals(expectedOutput, pack(part24,part8));
    }

    @Test
    void Bits32_24_8TestPackOnTrivialInPutMaxValue(){
        int part8 = 255;
        int part24 = 16777215;

        int expectedOutput = -1;

        Assertions.assertEquals(expectedOutput, pack(part24,part8));
    }

    //Don't know if it's planned: we can't use negative numbers for the 24 and 8 bits -> in a way it makes sense since
    // two's complement of a negative numbers is fulfill of 1 on the left on 32 bits, but a number such -128 should be
    // representable on 8 bits :/

    @Test
    void Bits32_24_8TestPackError1(){
        int part8 = 256;
        int part24 = 16777215;

        Assertions.assertThrows(IllegalArgumentException.class, ()->{
            pack(part24,part8);
        });
    }

    @Test
    void Bits32_24_8TestPackError2(){
        int part8 = 255;
        int part24 = 16777216;

        Assertions.assertThrows(IllegalArgumentException.class, ()->{
            pack(part24,part8);
        });
    }

    @Test
    void Bits32_24_8TestPackError3(){
        int part8 = 111255;
        int part24 = 116777216;

        Assertions.assertThrows(IllegalArgumentException.class, ()->{
            pack(part24,part8);
        });
    }

    @Test
    void Bits32_24_8UnPack8OnNonTrivialInput(){
        int packed = -686120993;

        int expected8bits = 223;
        Assertions.assertEquals(expected8bits, unpack8(packed));
    }

    @Test
    void Bits32_24_8UnPack8OnTrivialInput0(){
        int packed = 0;

        int expected8bits = 0;
        Assertions.assertEquals(expected8bits, unpack8(packed));
    }

    @Test
    void Bits32_24_8UnPack8OnTrivialInputMaxValue(){
        int packed = -1;

        int expected8bits = 255;
        Assertions.assertEquals(expected8bits, unpack8(packed));
    }

    @Test
    void Bits32_24_8UnPack24OnNonTrivialInput(){
        int packed = -686120993;

        int expected24bits = 14097055;
        Assertions.assertEquals(expected24bits, unpack24(packed));
    }

    @Test
    void Bits32_24_8UnPack24OnNonTrivialInput2(){
        int packed = 999999999;

        int expected24bits = 3906249;
        Assertions.assertEquals(expected24bits, unpack24(packed));
    }

    @Test
    void Bits32_24_8UnPack24OnTrivialInput0(){
        int packed = 0;

        int expected24bits = 0;
        Assertions.assertEquals(expected24bits, unpack24(packed));
    }

    @Test
    void Bits32_24_8UnPack24OnTrivialInputMaxValue(){
        int packed = -1;

        int expected24bits = 16777215;
        Assertions.assertEquals(expected24bits, unpack24(packed));
    }
}
