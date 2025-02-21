package ch.epfl.rechor;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

public class PackedRange {
    private PackedRange(){}

    public static int pack(int startInclusive, int endExclusive){
        /*int length = endExclusive - startInclusive - 1;
        int a = length << 8;
        Preconditions.checkArgument( length >> 8 ==0);
        int b = startInclusive << 24;
        Preconditions.checkArgument(b == 0);

        startInclusive = startInclusive << 8;
        */
        //Juste utilise pack
        return 2;
    }

    public static int length(int interval){
        //Utilise unpack

        return 2;
    }


}
