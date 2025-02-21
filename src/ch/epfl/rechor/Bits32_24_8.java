package ch.epfl.rechor;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public final class Bits32_24_8 {
    private Bits32_24_8() {}
    public static int pack(int bits24, int bits8){
        int a = bits24 <<8;
        int b = bits8 ;
        int c = a | b;
        return c;

    }
    //public static int unpack24(int bits32){}
    //public static int unpack8(int bits32){}




}
