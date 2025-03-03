package ch.epfl.rechor.journey;

import ch.epfl.rechor.FormatterFr;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

import static ch.epfl.rechor.journey.PackedCriteria.arrMins;
import static ch.epfl.rechor.journey.PackedCriteria.depMins;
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
            actualSize = 0;
            return this;
        }

        /**
         * will add the given criteria to the front if it is not dominated by the others (and removes those it dominates)
         * @param packedTuple the criteria to add
         * @return the builder with this addition done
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
            for (int j = i; j < actualSize; j++) {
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
                System.arraycopy(builder, 0, newFront, 0, i-1);
                newFront[i] = packedTuple;
                if (count < actualSize - i)  System.arraycopy(nonDominated, 0, newFront, i + 1, nonDominated.length);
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

        /**
         * @param arrMins the arrival minutes
         * @param changes the changes during the trip
         * @param payload the useful data
         * @return the Builder a criteria that has the given values added to it
         */
        public Builder add(int arrMins, int changes, int payload) {

            add(PackedCriteria.pack(arrMins, changes, payload));

            return this;
        }

        /**
         *
         * @param that another Builder
         * @return the Builder with all the criteria of the given Builder added to it
         */
        public Builder addAll(Builder that){
            that.forEach(this::add);
            return this;
        }

        /**
         * @param that another Builder
         * @param depMins departure minutes
         * @return True if at least on criteria dominates all the other Builder's criteria with the given departure minutes and False otherwise
         */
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

        /**
         * makes all the criteria of the builder do a given action
         * @param action the action to do
         */
        public void forEach(LongConsumer action){
            for (int i = 0; i< actualSize; i++){
                action.accept(builder[i]);
            }
        }

        /**
         * Makes the Builder into a Pareto Front
         * @return the built Pareto Front
         */
        public ParetoFront build(){
            if (actualSize == 0) return EMPTY;
            else {long [] front = new long[actualSize];
            System.arraycopy(builder, 0, front, 0, actualSize);
            return new ParetoFront(front);
            }
        }

        /**
         * @return the Builder and all its criteria in string format
         */
        public String toString(){
            return this.build().toString();
        }

    }


    /**
     * @return the size of the Pareto Front
     */
    public int size(){
        return front.length;
    }

    /**
     * @param arrMins arrival Minutes
     * @param changes number of changes
     * @return the criteria in the Pareto Front that has these values
     * @throws  NoSuchElementException if there is no such element in the front
     */
    public long get(int arrMins, int changes) {
        for (int i = 0; i < front.length; i++) {
            if (PackedCriteria.withoutDepMins(front[i])>>32 == (PackedCriteria.pack(arrMins, changes, 0)>>32))
                return front[i];
        }
        throw new NoSuchElementException();
    }

    /**
     * makes all the criteria of the front do a given action
     * @param action the action to do
     */
    public void forEach(LongConsumer action){
        for (int i = 0; i < front.length; i++) {
            action.accept(front[i]);
        }
    }

    /**
     * @return the front and all its criteria in string format
     */
    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("ParetoFront {");

        forEach(value -> {
            sb.append("(");
            if (PackedCriteria.hasDepMins(value)) {
                sb.append(FormatterFr.formatTime(LocalDateTime.of(2025, 03, 03 ,depMins(value)/60 ,depMins(value)%60, 0 ))).append(", ");
            }
            sb.append(FormatterFr.formatTime(LocalDateTime.of(2025, 03, 03 ,arrMins(value)/60 ,arrMins(value)%60, 0 )))
                    .append(", ")
                    .append(PackedCriteria.changes(value))
                    .append(")")
                    .append(", ");
        });
        if (sb.length() > 15) sb.delete(sb.length()-2, sb.length());
        sb.append("}");
        return sb.toString();

    }
}
