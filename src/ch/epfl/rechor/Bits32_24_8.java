package ch.epfl.rechor;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

public final class Bits32_24_8 {
    private Bits32_24_8() {}



    public static int pack(int bits24, int bits8){
        Preconditions.checkArgument( bits8 >> 8 ==0);
        Preconditions.checkArgument(bits24 >> 24 == 0);

        return bits24 << 8 | bits8;
    }


    public static int unpack24(int bits32){
        return bits32 >>> 24;
    }

    public static int unpack8(int bits32){
        return bits32 & 255;
    }




}
