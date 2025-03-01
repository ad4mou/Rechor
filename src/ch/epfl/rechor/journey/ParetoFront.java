package ch.epfl.rechor.journey;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

import static java.lang.String.valueOf;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * Represents a Pareto Front of optimisation criteria
 */
public final class ParetoFront {
    private long [] front;

    /**
     * Constructor of ParetoFront
     * @param front list of criteria
     */
    private ParetoFront(long [] front) {
        this.front = front;
    }
    public static final ParetoFront EMPTY = new ParetoFront(new long[0]);


    /**
     * Builder of ParetoFront
     */
    public static class Builder {

        private long[] builder;
        private int actualSize;

        /**
         * Default Constructor, creates an empty front
         */
        public Builder(){
            builder = new long[2];
            actualSize = 0;
        }

        /**
         * Copy Constructor
         * @param that the ParetoFront builder to copy
         */
        public Builder(Builder that){

            this.builder = new long[that.builder.length];
            System.arraycopy(that.builder,0, this.builder, 0, that.actualSize);
            this.actualSize = that.actualSize;
        }

        /**
         * @return true if the front is empty and false otherwise
         */
        public boolean isEmpty(){
            return actualSize == 0;
        }

        /**
         * @return the front builder with all the criteria removed
         */
        public Builder clear(){
            builder = new long[2];
            actualSize = 0;
            return this;
        }

        /**
         * add
         * @param packedTuple
         * @return
         */
        public Builder add(long packedTuple){
            int i = 0;
            long temp = packedTuple | 0xFFFFFFFL;

            // Search for the insert position of the Tuple
            while ((i < actualSize) && (builder[i] <= temp)) {
                if (PackedCriteria.dominatesOrIsEqual(builder[i], packedTuple)) return this;
                i++;
            }
            int count = 0;

            // See if the new tuple dominates some of the tuples after it
            long[] nonDominated = new long[actualSize - i];
            for (int j = i + 1; j < actualSize; j++) {
                if (PackedCriteria.dominatesOrIsEqual(packedTuple, builder[j])) {
                    count++;
                } else {
                    nonDominated[j - i - count] = builder[j];
                }
            }

            // If there is at least one tuple dominated by the new one
            if (count > 0) {
                while (!PackedCriteria.dominatesOrIsEqual(packedTuple, builder[i])) i++;
                long[] newFront = new long[builder.length];
                System.arraycopy(builder, 0, newFront, 0, i);
                newFront[i] = packedTuple;
                System.arraycopy(nonDominated, 0, newFront, i + 1, nonDominated.length);
                actualSize = i + nonDominated.length;
                builder = newFront;
            }

            // If no tuple is dominated by the new one
            else {
                // If capacity is equal to actual size, we increase the front size
                if (actualSize == builder.length) {
                    long[] newFront = new long[(int) Math.round(builder.length * 1.5)];
                    System.arraycopy(builder, 0, newFront, 0, i);
                    newFront[i] = packedTuple;
                    System.arraycopy(builder, i, newFront, i + 1, builder.length - i);
                    builder = newFront;
                }
                // If it's not, we simply add the tuple to its position
                else {
                    System.arraycopy(builder, i, builder, i + 1, actualSize - i);
                    builder[i] = packedTuple;
                }
                actualSize += 1;
            }
            return this;
        }

        public Builder add(int arrMins, int changes, int payload) {

            add(PackedCriteria.pack(arrMins, changes, payload));

            return this;
        }

        public Builder addAll(Builder that){
            that.forEach(this::add);
            return this;
        }

        public boolean fullyDominates(Builder that, int depMins){
            for (long l : builder) {
                boolean dominates = true;
                for (long value : that.builder) {
                    if (dominates) {
                        if (!PackedCriteria.dominatesOrIsEqual(l, PackedCriteria.withDepMins(value, depMins))) {
                            dominates = false;
                        }
                    }
                }
                if (dominates) return true;
            }
            return false;
        }

        public void forEach(LongConsumer action){
            for (int i = 0; i< actualSize; i++){
                action.accept(builder[i]);
            }
        }

        public ParetoFront build(){
            long [] front = new long[actualSize];
            System.arraycopy(builder, 0, front, 0, actualSize);
            return new ParetoFront(front);
        }

        public String toString(){
            return this.build().toString();
        }

    }



    public int size(){
        return front.length;
    }


    public long get(int arrMins, int changes) {
        for (int i = 0; i < front.length; i++) {
            if (PackedCriteria.withoutDepMins(front[i])>>32 == (PackedCriteria.pack(arrMins, changes, 0)>>32))
                return front[i];
        }
        throw new NoSuchElementException();
    }


    public void forEach(LongConsumer action){
        for (int i = 0; i < front.length; i++) {
            action.accept(front[i]);
        }
    }


    //Pas mal comme ca mais peut etre mieux
    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("ParetoFront [");

        forEach(value -> {
            sb.append("(");
            if (PackedCriteria.hasDepMins(value)) {
                sb.append("Departure: ").append(PackedCriteria.depMins(value)).append(", ");
            }
            sb.append("Arrival: ")
                    .append(PackedCriteria.arrMins(value))
                    .append(", Changes: ")
                    .append(PackedCriteria.changes(value))
                    .append(")")
                    .append(",");
        });
        if (sb.length() > 15) sb.deleteCharAt(sb.length()-1);
        sb.append("]");
        return sb.toString();

    }
}
