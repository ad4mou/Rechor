package ch.epfl.rechor;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

public class PackedRange {
    private PackedRange(){}

    public static int pack(int startInclusive, int endExclusive){
        int length = endExclusive - startInclusive;
        if ((startInclusive >> 24) != 0 || (length >> 8) != 0) {
            throw new IllegalArgumentException();
        }
        return Bits32_24_8.pack(startInclusive, length -1);
    }


    public static int length(int interval){
        return Bits32_24_8.unpack8(interval+1);
    }

    public static int startInclusive(int interval){
        return Bits32_24_8.unpack24(interval);
    }

    public static int endExclusive(int interval ){
        return Bits32_24_8.unpack24(interval) + Bits32_24_8.unpack8(interval) + 1;

    }


}
