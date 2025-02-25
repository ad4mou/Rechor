package ch.epfl.rechor.journey;

import java.util.function.LongConsumer;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public final class ParetoFront {
    private static long [] tableau;
    private ParetoFront(long [] tableau) {
        this.tableau = tableau;
    }
    public static final ParetoFront EMPTY = new ParetoFront(new long[0]);
    public static int size(){
        return tableau.length;
    }
    public static long get(int arrMins, int changes) {
        for (int i = 0; i < tableau.length; i++) {
            if (tableau[i]>>32 == (PackedCriteria.pack(arrMins, changes, 0)>>32));
        }

        return 0;
    }
    public static void forEach(LongConsumer action){};
}
