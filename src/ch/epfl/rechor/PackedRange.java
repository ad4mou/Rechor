package ch.epfl.rechor;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

public class PackedRange {
    private PackedRange(){}

    public static int pack(int startInclusive, int endExclusive){
        return Bits32_24_8.pack(startInclusive, endExclusive - startInclusive - 1);
    }


    public static int length(int interval){
        return Bits32_24_8.unpack8(interval);
    }

    public static int startInclusive(int interval){
        return Bits32_24_8.unpack24(interval);
    }

    public static int endExclusive(int interval ){
        return Bits32_24_8.unpack24(interval) + Bits32_24_8.unpack8(interval) + 1;


    }


}
