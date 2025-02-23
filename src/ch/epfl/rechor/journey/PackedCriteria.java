package ch.epfl.rechor.journey;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.Preconditions;

public class PackedCriteria {

    private PackedCriteria(){}

    public static long pack(int arrMins, int changes, int payload){
        Preconditions.checkArgument((arrMins < 2880)&&( arrMins>= -240));
        Preconditions.checkArgument(changes >> 7 == 0);

        arrMins += 240;
        arrMins = arrMins << 7;
        int criteria = arrMins | changes;

        return (long) criteria << 32 | Integer.toUnsignedLong(payload);

    }

    public static boolean hasDepMins( long criteria){
        return criteria >> 51 != 0;
    }

    public static int depMins(long criteria){
        Preconditions.checkArgument(hasDepMins(criteria));

        criteria = criteria >> 51;
        int depMins = (int) criteria;

        return depMins ; // j ai enleve le -240 car a aucun moment on le met en place enfaite
    }

    public static int arrMins(long criteria){
        criteria = criteria >>> 39;
        criteria = criteria & 4095;
        int arrMins = (int) criteria;

        return arrMins - 240;
    }

    public static int changes(long criteria){
        criteria = criteria >>> 32;
        criteria = criteria & 127;
        int changes = (int) criteria;

        return changes;
    }

    public static int payload(long criteria){
        return (int) criteria;
    }

    public static boolean dominatesOrIsEqual(long criteria1, long criteria2){
        boolean one = hasDepMins(criteria1);
        boolean two = hasDepMins(criteria2);
        boolean equal = (one == two);
        Preconditions.checkArgument(equal);
        boolean arr = arrMins(criteria1) <= arrMins(criteria2);
        boolean changes = changes(criteria1) <= changes(criteria2);
        if (one) {
        boolean dep = depMins(criteria1) >= depMins(criteria2);
            return dep && arr && changes;
        }
        return arr && changes;



    }

    public static long withoutDepMins(long criteria){
        long minus1 = (long) -1 >>> 13;
        return criteria & minus1;
    }

    public static long withDepMins(long criteria, int depMins1){
        return criteria | ((long) depMins1<<51);
    }

    public static long withAdditionalChange(long criteria){
        return criteria + (1L << 32);

    }

    public static long withPayload(long criteria, int payload1){
        long criteria2 = criteria >> 32;
        criteria2 = criteria << 32;
        return criteria2 | payload1;
    }









}
