package OtherTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static ch.epfl.rechor.PackedRange.*;

public class PackedRangeTest {

    @Test
    void packedRangeTestOnNonTrivialInput(){
        int startInclusive = 123456;
        int endExclusive = 123555;

        int expectedValue = 31604835;

        Assertions.assertEquals(expectedValue, pack(startInclusive,endExclusive));
    }

    @Test
    void packedRangeTestOnNonTrivialInput2(){
        int startInclusive = 3333333;
        int endExclusive = 3333555;

        int expectedValue = 853333470;

        Assertions.assertEquals(expectedValue, pack(startInclusive,endExclusive));
    }

    @Test
    void packedRangeTestOnNonTrivialInput3(){
        int startInclusive = 9999999;
        int endExclusive = 10000007;

        int expectedValue = -1734967544;

        Assertions.assertEquals(expectedValue, pack(startInclusive,endExclusive));
    }

    @Test
    void packedRangeTestOnTrivialInput(){
        int startInclusive = 0;
        int endExclusive = 0;

        int expectedValue = 0;

        Assertions.assertEquals(expectedValue, pack(startInclusive,endExclusive));
    }

    @Test
    void packedRangeTestOnTrivialInput2(){
        int startInclusive = 16777215;
        int endExclusive = 16777470;

        int expectedValue = -1;

        Assertions.assertEquals(expectedValue, pack(startInclusive,endExclusive));
    }

    @Test
    void packedRangeTestErrorMinBoundInvalid(){
        int startInclusive = 16777216;
        int endExclusive = 16777470;

        Assertions.assertThrows(IllegalArgumentException.class, ()-> {pack(startInclusive,endExclusive);});
    }

    @Test
    void packedRangeTestErrorMinBoundInvalid2(){
        int startInclusive = 1677721612;
        int endExclusive = 1677721613;

        Assertions.assertThrows(IllegalArgumentException.class, ()-> {pack(startInclusive,endExclusive);});
    }

    @Test
    void packedRangeTestErrorInvalidRange(){
        int startInclusive = 123456;
        int endExclusive = 234567;

        Assertions.assertThrows(IllegalArgumentException.class, ()-> {pack(startInclusive,endExclusive);});
    }

    @Test
    void packedRangeTestErrorInvalidRange2(){
        int startInclusive = 123456;
        int endExclusive = 123712;

        Assertions.assertThrows(IllegalArgumentException.class, ()-> {pack(startInclusive,endExclusive);});
    }

    @Test
    void packedRangeTestLengthOnNonTrivialInputs(){
        int packedRange = 987654321;

        int expectedValue = 177;

        Assertions.assertEquals(expectedValue,length(packedRange));
    }

    @Test
    void packedRangeTestLengthOnNonTrivialInputs2(){
        int packedRange = -987654321;

        int expectedValue = 79;

        Assertions.assertEquals(expectedValue,length(packedRange));
    }

    @Test
    void packedRangeTestLengthOnTrivialInputs(){
        int packedRange = 0;

        int expectedValue = 0;

        Assertions.assertEquals(expectedValue,length(packedRange));
    }

    @Test
    void packedRangeTestLengthOnTrivialInputs2(){
        int packedRange = -1;

        int expectedValue = 255;

        Assertions.assertEquals(expectedValue,length(packedRange));
    }

    @Test
    void packedRangeTestLengthOnNonTrivialInputs3(){
        int packedRange = 1;

        int expectedValue = 1;

        Assertions.assertEquals(expectedValue,length(packedRange));
    }
    @Test
    void packedRangeTestLemgthOnNonTrivialInputs4(){
        int packedRange = 256;

        int expectedValue = 0;

        Assertions.assertEquals(expectedValue,length(packedRange));
    }

    @Test
    void packedRangeTestStartInclusiveOnNonTrivialInputs(){
        int packedRange = 987654321;

        int expectedValue = 3858024;

        Assertions.assertEquals(expectedValue,startInclusive(packedRange));
    }

    @Test
    void packedRangeTestStartInclusiveOnNonTrivialInputs2(){
        int packedRange = -987654321;

        int expectedValue = 12919191;

        Assertions.assertEquals(expectedValue,startInclusive(packedRange));
    }

    @Test
    void packedRangeTestStartInclusiveOnTrivialInputs(){
        int packedRange = 0;

        int expectedValue = 0;

        Assertions.assertEquals(expectedValue,startInclusive(packedRange));
    }

    @Test
    void packedRangeTestStartInclusiveOnTrivialInputs2(){
        int packedRange = -1;

        int expectedValue = 16777215;

        Assertions.assertEquals(expectedValue,startInclusive(packedRange));
    }

    @Test
    void packedRangeTestStartInclusiveOnTrivialInputs3(){
        int packedRange = 1;

        int expectedValue = 0;

        Assertions.assertEquals(expectedValue,startInclusive(packedRange));
    }
    @Test
    void packedRangeTestStartInclusiveOnTrivialInputs4(){
        int packedRange = 256;

        int expectedValue = 1;

        Assertions.assertEquals(expectedValue,startInclusive(packedRange));
    }

    ///

    @Test
    void packedRangeTestEndExclusiveOnNonTrivialInputs(){
        int packedRange = 987654321;

        int expectedValue = 3858201;

        Assertions.assertEquals(expectedValue,endExclusive(packedRange));
    }

    @Test
    void packedRangeTestEndExclusiveOnNonTrivialInputs2(){
        int packedRange = -987654321;

        int expectedValue = 12919270;

        Assertions.assertEquals(expectedValue,endExclusive(packedRange));
    }


    @Test
    void packedRangeTestEndExclusiveOnTrivialInputs(){
        int packedRange = 0;

        int expectedValue = 0;

        Assertions.assertEquals(expectedValue,endExclusive(packedRange));
    }

    @Test
    void packedRangeTestEndExclusiveOnTrivialInputs2(){
        int packedRange = -1;

        int expectedValue = 16777470;

        Assertions.assertEquals(expectedValue,endExclusive(packedRange));
    }

    @Test
    void packedRangeTestEndExclusiveOnTrivialInputs3(){
        int packedRange = 1;

        int expectedValue = 1;

        Assertions.assertEquals(expectedValue,endExclusive(packedRange));
    }
    @Test
    void packedRangeTestEndExclusiveOnTrivialInputs4(){
        int packedRange = 256;

        int expectedValue = 1;

        Assertions.assertEquals(expectedValue,endExclusive(packedRange));
    }
}
