package ch.epfl.rechor.journey;

import java.util.NoSuchElementException;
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
            if (tableau[i]>>32 == (PackedCriteria.pack(arrMins, changes, 0)>>32))
                return tableau[i];
        }
        throw new NoSuchElementException();
    // a verfie la methode
    }
    public static void forEach(LongConsumer action){
        for (int i = 0; i < tableau.length; i++) {
            action.accept(tableau[i]);
        }
    }
    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("ParetoFront [");
        for (int i = 0; i < tableau.length; i++) {
            int arrival = PackedCriteria.arrMins(tableau[i]);
            int changes = PackedCriteria.changes(tableau[i]);
            if (PackedCriteria.hasDepMins(tableau[i])){
                int departure = PackedCriteria.depMins(tableau[i]);
                sb.append("(Departure: ").
                        append(departure).
                        append(", Arrival: ").
                        append(arrival).
                        append(", Changes: ").
                        append(changes).
                        append(")");

            }else sb.append("(Arrival: ")
                    .append(arrival)
                    .append(", Changes: ")
                    .append(changes)
                    .append(")");
            if (i != tableau.length - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();

    }
}
