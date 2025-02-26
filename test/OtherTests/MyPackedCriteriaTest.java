package OtherTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static ch.epfl.rechor.journey.PackedCriteria.*;

public class MyPackedCriteriaTest {

    @Test
    void PackedCriteriaTestPackOnNonTrivialInputs(){
        int harr = 2200;
        int ch = 100;
        int payload = -123456789;

        long expectedValue = 1341837854126827L;//0b0000000000000100110001000110010011111000101001000011001011101011

        long packed = pack(harr,ch,payload);
        Assertions.assertEquals(expectedValue, packed);
    }

    @Test
    void PackedCriteriaTestPackOnNonTrivialInputs2(){
        int harr = 200; //0b 000110111000 (+240 = 440)
        int ch = 112;
        int payload = -1234;

        long expectedValue = 242377889413934L;//0b0000000000000000110111000111000011111111111111111111101100101110

        long packed = pack(harr,ch,payload);

        Assertions.assertEquals(expectedValue, packed);
    }

    @Test
    void PackedCriteriaTestPackOnNonTrivialInputs3(){
        int harr = -223; //0b00010001 (+240 =17)
        int ch = 4;
        int payload = 987654321;

        long expectedValue = 9364016359601L;//0b0000000000000111100100001000010000111010110111100110100010110001

        long packed = pack(harr,ch,payload);

        Assertions.assertEquals(expectedValue, packed);
    }

    @Test
    void PackedCriteriaTestPackOnNonTrivialInputs4(){
        int harr = -14; //0000000011100010 (+240 = 226)
        int ch = 12;
        int payload = -987654321;

        long expectedValue = 124299660859215L;//0b0000000000000000011100010000110011000101001000011001011101001111

        long packed = pack(harr,ch,payload);

        Assertions.assertEquals(expectedValue, packed);
    }

    @Test
    void PackedCriteriaTestPackOnTrivialInputs(){
        int harr = 0;
        int ch = 0;
        int payload = 0;

        long expectedValue = 131941395333120L;

        long packed = pack(harr,ch,payload);

        Assertions.assertEquals(expectedValue, packed);
    }

    @Test
    void PackedCriteriaTestPackOnTrivialInputs2(){
        int harr = 2879; //0b0000110000101111 (+240 = 3119)
        int ch = 127;
        int payload = -1;

        long expectedValue = 1715238139330559L;//0b0000000000000110000101111111111111111111111111111111111111111111

        long packed = pack(harr,ch,payload);

        Assertions.assertEquals(expectedValue, packed);
    }

    @Test
    void PackedCriteriaTestPackOnTrivialInputs3(){
        int harr = -240;
        int ch = 127;
        int payload = Integer.MAX_VALUE;

        long expectedValue = 547608330239L;//0b0000000000000000000000000111111101111111111111111111111111111111

        long packed = pack(harr,ch,payload);

        Assertions.assertEquals(expectedValue, packed);
    }

    @Test
    void PackedCriteriaTestPackOnTrivialInputs4(){
        int harr = 0;
        int ch = 0;
        int payload = Integer.MIN_VALUE;

        long expectedValue = 131943542816768L;//0b0000000000000000011110000000000010000000000000000000000000000000

        long packed = pack(harr,ch,payload);

        Assertions.assertEquals(expectedValue, packed);
    }

    @Test
    void PackedCriteriaTestPackOnErrorExpectation(){
        int harr = 2880;
        int ch = 0;
        int payload = 12;

        Assertions.assertThrows(IllegalArgumentException.class,()->{pack(harr,ch,payload);});
    }

    @Test
    void PackedCriteriaTestPackOnErrorExpectation2(){
        int harr = -241;
        int ch = 0;
        int payload = 12;

        Assertions.assertThrows(IllegalArgumentException.class,()->{pack(harr,ch,payload);});
    }

    @Test
    void PackedCriteriaTestPackOnErrorExpectation3(){
        int harr = 0;
        int ch = 128;
        int payload = 12;

        Assertions.assertThrows(IllegalArgumentException.class,()->{pack(harr,ch,payload);});
    }

    @Test
    void PackedCriteriaTestPackOnErrorExpectation4(){
        int harr = 0;
        int ch = -12;
        int payload = 12;

        Assertions.assertThrows(IllegalArgumentException.class,()->{pack(harr,ch,payload);});
    }

    @Test
    void PackedCriteriaTestPackOnErrorExpectation5(){
        int harr = 3456;
        int ch = 12;
        int payload = 12;

        Assertions.assertThrows(IllegalArgumentException.class,()->{pack(harr,ch,payload);});
    }

    @Test
    void PackedCriteriaTestHasDepMinsOnNonTrivialValue(){

        long packed = 2147483648L;

        Assertions.assertFalse(hasDepMins(packed));
    }

    @Test
    void PackedCriteriaTestHasDepMinsOnNonTrivialValue2(){

        long packed = 2120406026682367L;

        Assertions.assertFalse(hasDepMins(packed));
    }

    @Test
    void PackedCriteriaTestHasDepMinsOnNonTrivialValue3(){

        long packed = 1209896458793707L;

        Assertions.assertFalse(hasDepMins(packed));
    }

    @Test
    void PackedCriteriaTestHasDepMinsOnNonTrivialValue4(){

        long packed = 3352798528790331391L;

        Assertions.assertTrue(hasDepMins(packed));
    }

    @Test
    void PackedCriteriaTestHasDepMinsOnNonTrivialValue5(){

        long packed = 1406332980198388459L;

        Assertions.assertTrue(hasDepMins(packed));
    }

    @Test
    void PackedCriteriaTestHasDepMinsOnNonTrivialValue6(){

        long packed = 3461696272478955L;

        Assertions.assertTrue(hasDepMins(packed));
    }

    @Test
    void PackedCriteriaTestHasDepMinsOnTrivialValue(){

        long packed = 0L;

        Assertions.assertFalse(hasDepMins(packed));
    }

    @Test
    void PackedCriteriaTestHasDepMinsOnTrivialValue2(){

        long packed = 1583296743997439L;

        Assertions.assertFalse(hasDepMins(packed));
    }

    //#######################

    @Test
    void PackedCriteriaTestdepMinsOnNonTrivialInputs(){

        long packed = 3714427789225767659L;

        long expectedValue = 2206; //4095 - 1649 - 240

        Assertions.assertEquals(expectedValue,depMins(packed));
    }

    @Test
    void PackedCriteriaTestdepMinsOnNonTrivialInputs2(){

        long packed = 6952515921305350891L;

        long expectedValue = 768;//4095 - 240 - 3087

        Assertions.assertEquals(expectedValue,depMins(packed));
    }

    @Test
    void PackedCriteriaTestdepMinsOnNonTrivialInputs3(){

        long packed = 15226037021442047L;

        long expectedValue = 3849;//4095 - 240 - 6

        Assertions.assertEquals(expectedValue,depMins(packed));
    }

    @Test
    void PackedCriteriaTestdepMinsOnTrivialInputs1(){

        long packed = 7024864818755185322L;

        long expectedValue = 736;//4095-240-3119

        Assertions.assertEquals(expectedValue,depMins(packed));
    }

    @Test
    void PackedCriteriaTestdepMinsOnTrivialInputs2(){

        long packed = 7889555947210320554L;

        long expectedValue = 352; //4095 - 3119 - 240

        Assertions.assertEquals(expectedValue,depMins(packed));
    }

    //#######################

    @Test
    void PackedCriteriaTestarrMinsOnNonTrivialInputs(){

        long packed = 7024864818755185322L;

        long expectedValue = 2490;

        Assertions.assertEquals(expectedValue,arrMins(packed));
    }

    @Test
    void PackedCriteriaTestarrMinsOnNonTrivialInputs2(){

        long packed = 15155668277264383L;

        long expectedValue = 2751;

        Assertions.assertEquals(expectedValue,arrMins(packed));
    }

    @Test
    void PackedCriteriaTestarrMinsOnNonTrivialInputs3(){

        long packed = 67580356904516655L;

        long expectedValue = -193;

        Assertions.assertEquals(expectedValue,arrMins(packed));
    }

    @Test
    void PackedCriteriaTestarrMinsOnTrivialInputs(){

        long packed = 3892825062400846157L;

        long expectedValue = 2879;

        Assertions.assertEquals(expectedValue,arrMins(packed));
    }

    @Test
    void PackedCriteriaTestarrMinsOnTrivialInputs1(){

        long packed = 0;

        long expectedValue = -240;

        Assertions.assertEquals(expectedValue,arrMins(packed));
    }

    @Test
    void PackedCriteriaTestChangesOnNonTrivialInputs(){

        long packed = 7024864818755185322L;

        long expectedValue = 85;

        Assertions.assertEquals(expectedValue,changes(packed));
    }

    @Test
    void PackedCriteriaTestChangesOnNonTrivialInputs2(){

        long packed = 15155668277264383L;

        long expectedValue = 127;

        Assertions.assertEquals(expectedValue,changes(packed));
    }

    @Test
    void PackedCriteriaTestChangesOnTrivialInputs(){

        long packed = 0;

        long expectedValue = 0;

        Assertions.assertEquals(expectedValue,changes(packed));
    }

    @Test
    void PackedCriteriaTestChangesOnTrivialInputs2(){

        long packed = 545460846592L; //0b0000000000000000000000000111111100000000000000000000000000000000

        long expectedValue = 127;

        Assertions.assertEquals(expectedValue,changes(packed));
    }

    @Test
    void PackedCriteriaTestPayloadNonTrivialInputs(){

        long packed = 7024864818755185322L;

        long expectedValue = 1426762410;

        Assertions.assertEquals(expectedValue,payload(packed));
    }

    @Test
    void PackedCriteriaTestPayloadNonTrivialInputs2(){

        long packed = 15155662747311102L;

        long expectedValue = -1234985986;

        Assertions.assertEquals(expectedValue,payload(packed));
    }

    @Test
    void PackedCriteriaTestPayloadTrivialInputs(){

        long packed = 0;

        long expectedValue = 0;

        Assertions.assertEquals(expectedValue,payload(packed));
    }

    @Test
    void PackedCriteriaTestPayloadTrivialInputs2(){

        long packed = -1;

        long expectedValue = -1;

        Assertions.assertEquals(expectedValue,payload(packed));
    }

    @Test
    void PackedCriteriaTestPayloadTrivialInputs3(){

        long packed = 4294967295L;

        long expectedValue = -1;

        Assertions.assertEquals(expectedValue,payload(packed));
    }

    @Test
    void PackedCriteriaTestPayloadTrivialInputs4(){

        long packed = Integer.MAX_VALUE;

        long expectedValue = Integer.MAX_VALUE;

        Assertions.assertEquals(expectedValue,payload(packed));
    }

    @Test
    void PackedCriteriaTestPayloadTrivialInputs5(){

        long packed = 9223372034707292160L;

        long expectedValue = Integer.MIN_VALUE;

        Assertions.assertEquals(expectedValue,payload(packed));
    }


    //#######################
    @Test
    void PackedCriteriaTestCriteriaDOEOnNontrivialInputs(){

        long criteria1 = 3892825062400846157L;//2127 . 2879 . 68 0 011011000000 110000101111 100010011101001001000111110100101001101
        long criteria2 = 2739903558127937869L;//2639 . 2879 . 68 0 010011000000 110000101111 100010011111101000010110110100101001101

        Assertions.assertTrue(dominatesOrIsEqual(criteria2,criteria1));
    }

    @Test
    void PackedCriteriaTestCriteriaDOEOnNontrivialInputs2(){

        long criteria1 = 7024864818755185322L;//736 . 2490 . 85 0 110000101111 101010101010 1010101 01010101000010101010101010101010
        long criteria2 = 3164578589266578306L;//2401 . 1214 . 117 0 010101111101 010110101110 1110101 11010101000010101000101110000010

        Assertions.assertFalse(dominatesOrIsEqual(criteria2,criteria1));
    }
    @Test
    void PackedCriteriaTestCriteriaDOEOnNontrivialInputs3(){

        long criteria1 = 7024864818755185322L;//736 . 2490 . 85 0 110000101111 101010101010 1010101 01010101000010101010101010101010
        long criteria2 = 3164578589266578306L;//2401 . 1214 . 117 0 010101111101 010110101110 1110101 11010101000010101000101110000010
        //peu importe l'incohérence le but est de tester la comparaison
        Assertions.assertFalse(dominatesOrIsEqual(criteria1,criteria2));
    }
    @Test
    void PackedCriteriaTestCriteriaDOEOnNontrivialInputs4(){


        long criteria1 = 15226037021442047L;// 3849 . 2879 . 127 0 000000000110 110000101111 111111111111111111111111111111111111111
        long criteria2 = 6952515921305350891L;//768 . 1960 . 100 0 110000001111 100010011000 1100100 11111000101001110011001011101011


        Assertions.assertFalse(dominatesOrIsEqual(criteria1,criteria2));
    }
    @Test
    void PackedCriteriaTestCriteriaDOEOnNonTrivialInputs5(){

        long criteria1 = 9364016359601L;
        long criteria2 = 124299660859215L;

        Assertions.assertTrue(dominatesOrIsEqual(criteria1,criteria2));
    }
    @Test
    void PackedCriteriaTestCriteriaDOEOnNontrivialInputs6(){

        long criteria1 = 3892825062400846157L;//2127 . 2879 . 68 0 011011000000 110000101111 100010011101001001000111110100101001101
        long criteria2 = 2739904107883751757L;//2639 . 2880 . 68 0 010011000000 110000110000 100010011111101000010110110100101001101

        Assertions.assertFalse(dominatesOrIsEqual(criteria2,criteria1));
    }

    @Test
    void PackedCriteriaTestCriteriaDOEOnTrivialInputs(){

        long criteria1 = 7024864818755185322L;
        long criteria2 = 7024864818755185322L;

        Assertions.assertTrue(dominatesOrIsEqual(criteria1,criteria2));
    }

    @Test
    void PackedCriteriaTestCriteriaDOEError(){

        long criteria1 = 547608330239L;
        long criteria2 = 7024864818755185322L;

        Assertions.assertThrows(IllegalArgumentException.class,()->dominatesOrIsEqual(criteria1,criteria2));
    }

    @Test
    void PackedCriteriaTestCriteriaDOEError2(){

        long criteria1 = 7024864818755185322L;
        long criteria2 = 547608330239L;

        Assertions.assertThrows(IllegalArgumentException.class,()-> dominatesOrIsEqual(criteria1,criteria2));
    }


    //#######################

    @Test
    void PackedCriteriaTestWithoutDepMinsOnNonTrivialInputs(){

        long criteria = 7024864818755185322L;

        long expectedValue = 1501199870896810L;

        Assertions.assertEquals(expectedValue,withoutDepMins(criteria));
    }

    @Test
    void PackedCriteriaTestWithoutDepMinsOnNonTrivialInputs2(){

        long criteria = 15155668277264383L;

        long expectedValue = 1644869395152895L;

        Assertions.assertEquals(expectedValue,withoutDepMins(criteria));
    }

    @Test
    void PackedCriteriaTestWithoutDepMinsOnNonTrivialInputs3(){

        long criteria = 3892825062400846157L;

        long expectedValue = 1714984352737613L;

        Assertions.assertEquals(expectedValue,withoutDepMins(criteria));
    }

    @Test
    void PackedCriteriaTestWithoutDepMinsOnTrivialInputs(){

        long criteria = 0;

        long expectedValue = 0;

        Assertions.assertEquals(expectedValue,withoutDepMins(criteria));
    }

    @Test
    void PackedCriteriaTestWithoutDepMinsOnTrivialInputs2(){

        long criteria = 1714984352737613L;

        long expectedValue = 1714984352737613L;

        Assertions.assertEquals(expectedValue,withoutDepMins(criteria));
    }


    //#######################

    @Test
    void PackedCriteriaTestWithDepMinsOnNonTrivialInputs(){

        long criteria = 1714984352737613L; // 0 000000000000 110000101111 100010011101001001000111110100101001101
        int hdep = 2160;//011010011111

        long expectedValue = 3818515668549232973L;// 0 011010011111 110000101111 100010011101001001000111110100101001101

        Assertions.assertEquals(expectedValue,withDepMins(criteria,hdep));
    }

    @Test
    void PackedCriteriaTestWithDepMinsOnNonTrivialInputs2(){

        long criteria = 67580356904516655L; //0 000000011110 000000101111 111100111111111000101100111110000101111
        int hdep = -20;//111100100011

        long expectedValue = 8725750640524295215L;//0 111100100011 000000101111 111100111111111000101100111110000101111

        Assertions.assertEquals(expectedValue,withDepMins(criteria,hdep));
    }

    @Test
    void PackedCriteriaTestWithDepMinsOnTrivialInputs(){

        long criteria = 1714984352737613L; //0 000000000000 110000101111 100010011101001001000111110100101001101
        int hdep = -240;//111111111111

        long expectedValue = 9222835221393828173L;//0 111111111111 110000101111 100010011101001001000111110100101001101

        Assertions.assertEquals(expectedValue,withDepMins(criteria,hdep));
    }
    @Test
    void PackedCriteriaTestWithDepMinsOnTrivialInputs2(){

        long criteria = 67580356904516655L;//0 000000011110 000000101111 111100111111111000101100111110000101111
        int hdep = -240;//111111111111

        long expectedValue = 9221146599535049775L;//0 111111111111 000000101111 111100111111111000101100111110000101111

        Assertions.assertEquals(expectedValue,withDepMins(criteria,hdep));
    }

    @Test
    void PackedCriteriaTestWithDepMinsOnTrivialInputs3(){

        long criteria = 0;// 0 0...
        int hdep = -240;//111111111111

        long expectedValue = 9221120237041090560L;// 0 111111111111 000000000000 0000000 00000000000000000000000000000000

        Assertions.assertEquals(expectedValue,withDepMins(criteria,hdep));
    }

    @Test
    void PackedCriteriaTestWithDepMinsOnTrivialInputs4(){

        long criteria = 0;// 0 0...
        int hdep = 2879;//001111010000

        long expectedValue = 2197756618156802048L;// 0 001111010000 000000000000 0000000 00000000000000000000000000000000

        Assertions.assertEquals(expectedValue,withDepMins(criteria,hdep));
    }


    //#######################

    @Test
    void PackedCriteriaTestWithAdditionalChangeOnNonTrivialInputs(){

        long criteria = 67580356904516655L;

        long expectedValue = 67580361199483951L;

        Assertions.assertEquals(expectedValue,withAdditionalChange(criteria));
    }

    @Test
    void PackedCriteriaTestWithAdditionalChangeOnNonTrivialInputs2(){

        long criteria = 1714984352737613L;

        long expectedValue = 1714988647704909L;

        Assertions.assertEquals(expectedValue,withAdditionalChange(criteria));
    }

    @Test
    void PackedCriteriaTestWithAdditionalChangeOnTrivialInputs(){

        long criteria = 0;

        long expectedValue = 4294967296L;

        Assertions.assertEquals(expectedValue,withAdditionalChange(criteria));
    }

    @Test
    void PackedCriteriaTestWithAdditionalChangeOnTrivialInputs2(){

        long criteria = 9223372028264841216L;

        long expectedValue = 9223372032559808512L;

        Assertions.assertEquals(expectedValue,withAdditionalChange(criteria));
    }

    @Test
    void PackedCriteriaTestWithPayloadOnNonTrivialInputs(){

        long criteria = 9223372028264841216L;

        int payload = 123456789;

        long expectedValue = 9223372028388298005L;

        Assertions.assertEquals(expectedValue,withPayload(criteria,payload));
    }

    @Test
    void PackedCriteriaTestWithPayloadOnNonTrivialInputs2(){

        long criteria = 1714984352737613L;

        int payload = -987654321;

        long expectedValue = 1714983748605775L;

        Assertions.assertEquals(expectedValue,withPayload(criteria,payload));
    }

    @Test
    void PackedCriteriaTestWithPayloadOnNonTrivialInputs3(){

        long criteria = 67580356904516655L;

        int payload = -987654321;

        long expectedValue = 67580355932165967L;

        Assertions.assertEquals(expectedValue,withPayload(criteria,payload));
    }

    @Test
    void PackedCriteriaTestWithPayloadOnTrivialInputs(){

        long criteria = 1714984352737613L;

        int payload = 0;

        long expectedValue = 1714980441292800L;

        Assertions.assertEquals(expectedValue,withPayload(criteria,payload));
    }

    @Test
    void PackedCriteriaTestWithPayloadOnTrivialInputs2(){

        long criteria = 67580356904516655L;

        int payload = -1;

        long expectedValue = 67580356919820287L;

        Assertions.assertEquals(expectedValue,withPayload(criteria,payload));
    }
}
