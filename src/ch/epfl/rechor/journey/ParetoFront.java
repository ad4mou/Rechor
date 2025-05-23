package ch.epfl.rechor.journey;

import ch.epfl.rechor.FormatterFr;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

import static ch.epfl.rechor.journey.PackedCriteria.*;

/**
 * Represents a Pareto Front of optimisation criteria
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class ParetoFront {
    public static final ParetoFront EMPTY = new ParetoFront(new long[0]);
    private final long[] front;

    /**
     * Constructor of ParetoFront
     * @param front array of criteria
     */
    private ParetoFront(long[] front) {
        this.front = front;
    }

    /**
     * returns the size of the Pareto Front
     *
     * @return the size of the Pareto Front
     */
    public int size() {
        return front.length;
    }

    /**
     * returns the criteria in the Pareto Front that has these values
     *
     * @param arrMins arrival Minutes
     * @param changes number of changes
     * @return the criteria in the Pareto Front that has these values
     * @throws NoSuchElementException if there is no such element in the front
     */
    public long get(int arrMins, int changes) {
        for (long l : front) {
            if (withoutDepMins(l) >> 32 == (pack(arrMins, changes, 0) >> 32))
                return l;
        }
        throw new NoSuchElementException();
    }

    /**
     * makes all the criteria of the front do a given action
     *
     * @param action the action to do
     */
    public void forEach(LongConsumer action) {
        for (long l : front) {
            action.accept(l);
        }
    }

    /**
     * returns the front and all its criteria in string format
     *
     * @return the front and all its criteria in string format
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ParetoFront {");

        forEach(value -> {
            sb.append("(");
            if (PackedCriteria.hasDepMins(value)) {
                if (depMins(value) < 0) {
                    if (depMins(value) % 60 != 0)
                        sb.append(FormatterFr.formatTime(LocalDateTime.of(2025, 3,
                                3, Math.floorMod(depMins(value) / 60 - 1, 24),
                                Math.floorMod(depMins(value), 60), 0)));
                    else
                        sb.append(FormatterFr.formatTime(LocalDateTime.of(2025, 3,
                                3, Math.floorMod(depMins(value) / 60, 24),
                                Math.floorMod(depMins(value), 60), 0)));
                    sb.append("[J-1]");
                } else {
                    sb.append(FormatterFr.formatTime(LocalDateTime.of(2025, 3,
                            3, Math.floorMod(depMins(value) / 60, 24),
                            Math.floorMod(depMins(value), 60), 0)));
                    if (depMins(value) >= 24 * 60) sb.append("[J+1]");
                }
                sb.append(", ");
            }

            if (arrMins(value) < 0) {
                if (arrMins(value) % 60 != 0)
                    sb.append(FormatterFr.formatTime(LocalDateTime.of(2025, 3,
                            3, Math.floorMod(arrMins(value) / 60 - 1, 24),
                            Math.floorMod(arrMins(value), 60), 0)));
                else
                    sb.append(FormatterFr.formatTime(LocalDateTime.of(2025, 3,
                            3, Math.floorMod(arrMins(value) / 60, 24),
                            Math.floorMod(arrMins(value), 60), 0)));
                sb.append("[J-1]");
            } else {
                sb.append(FormatterFr.formatTime(LocalDateTime.of(2025, 3, 3,
                        Math.floorMod(arrMins(value) / 60, 24), Math.floorMod(arrMins(value), 60)
                        , 0)));
                if (arrMins(value) >= 24 * 60) sb.append("[J+1]");
            }
            sb.append(", ")
                    .append(PackedCriteria.changes(value))
                    .append(")")
                    .append(", ");
        });
        if (sb.length() > 15) sb.delete(sb.length() - 2, sb.length());
        sb.append("}");
        return sb.toString();

    }

    /**
     * Builder of ParetoFront
     */
    public static class Builder {

        private long[] builder;
        private int actualSize;

        /**
         * Default Constructor, creates an empty front
         */
        public Builder() {
            builder = new long[2];
            actualSize = 0;
        }

        /**
         * Copy Constructor
         *
         * @param that the ParetoFront builder to copy
         */
        public Builder(Builder that) {

            this.builder = new long[that.builder.length];
            System.arraycopy(that.builder, 0, this.builder, 0, that.actualSize);
            this.actualSize = that.actualSize;
        }

        /**
         * returns true if the front is empty and false otherwise
         *
         * @return true if the front is empty and false otherwise
         */
        public boolean isEmpty() {
            return actualSize == 0;
        }

        /**
         * returns the front builder with all the criteria removed
         *
         * @return the front builder with all the criteria removed
         */
        public Builder clear() {
            actualSize = 0;
            return this;
        }

        /**
         * will add the given criteria to the front if it is not dominated by the others (and
         * removes those it dominates)
         *
         * @param packedTuple the criteria to add
         * @return the builder with this addition done
         */
        public Builder add(long packedTuple) {
            int i = 0;
            long temp = packedTuple | 0xFFFFFFFL;

            // Search for the insert position of the Tuple
            while (i < actualSize && builder[i] <= temp) {
                if (dominatesOrIsEqual(builder[i], packedTuple)) return this;
                i++;
            }

            int Dominated = 0;
            int notDominated = 0;
            // See if the new tuple dominates some of the tuples after it
            for (int j = i; j < actualSize; j++) {
                if (!dominatesOrIsEqual(packedTuple, builder[j])) {
                    notDominated++;
                    builder[i - 1 + notDominated] = builder[j];
                } else Dominated++;
            }

            // If there is at least one tuple dominated by the new one
            if (Dominated > 0) {

                long[] newFront = new long[builder.length];
                System.arraycopy(builder, 0, newFront, 0, i);
                newFront[i] = packedTuple;
                if (notDominated != 0)
                    System.arraycopy(builder, i, newFront, i + 1, notDominated);
                actualSize = i + 1 + notDominated;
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
         * return the Builder with a criteria that has the given values added to it
         *
         * @param arrMins the arrival minutes
         * @param changes the changes during the trip
         * @param payload the useful data
         * @return the Builder with a criteria that has the given values added to it
         */
        public Builder add(int arrMins, int changes, int payload) {
            add(pack(arrMins, changes, payload));
            return this;
        }

        /**
         * return the Builder with all the criteria of the given Builder added to it
         *
         * @param that another Builder
         * @return the Builder with all the criteria of the given Builder added to it
         */
        public Builder addAll(Builder that) {
            that.forEach(this::add);
            return this;
        }

        /**
         * returns True if at least a criteria dominates all the other Builder's criteria with
         *          * the given departure minutes and False otherwise
         *
         * @param that    another Builder
         * @param depMins departure minutes
         * @return True if at least a criteria dominates all the other Builder's criteria with
         * the given departure minutes and False otherwise
         */
        public boolean fullyDominates(Builder that, int depMins) {
            boolean atLeastOneDominates = true;
            for (int i = 0; i< that.actualSize; i++){
                atLeastOneDominates = false;
                for (int j = 0; j<actualSize; j++){
                    if (dominatesOrIsEqual(builder[j], withDepMins(that.builder[i], depMins))){
                        atLeastOneDominates = true;
                    }
                }
                if (!atLeastOneDominates) return false;
            }
            return atLeastOneDominates;


        }


        /**
         * makes all the criteria of the builder do a given action
         *
         * @param action the action to do
         */
        public void forEach(LongConsumer action) {
            for (int i = 0; i < actualSize; i++) {
                action.accept(builder[i]);
            }
        }

        /**
         * returns the built Pareto Front
         *
         * @return the built Pareto Front
         */
        public ParetoFront build() {
            if (actualSize == 0) return EMPTY;
            else {
                long[] front = new long[actualSize];
                System.arraycopy(builder, 0, front, 0, actualSize);
                return new ParetoFront(front);
            }
        }

        /**
         * returns the Builder and all its criteria in string format
         *
         * @return the Builder and all its criteria in string format
         */
        public String toString() {
            return this.build().toString();
        }

    }
}
