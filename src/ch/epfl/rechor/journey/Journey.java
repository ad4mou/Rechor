package ch.epfl.rechor.journey;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static ch.epfl.rechor.Preconditions.*;


/**
 * class to represent a journey to go from one place to another
 *
 * @param legs the different steps taken during the journey
 *
 * @author: Adam Damou (391907)
 * @author: Sacha Barnave-Gaffney (391280)
 */
public record Journey(List<Leg> legs) {

    /**
     * returns the departure stop of a leg
     * @return the departure stop of a leg
     */
    public Stop depStop() {
        return legs.getFirst().depStop();
    }

    /**
     * returns the arrival stop of a leg
     * @return the arrival stop of a leg
     */
    public Stop arrStop() {
        return legs.getLast().arrStop();
    }

    /**
     * returns the departure time of a leg
     * @return the departure time of a leg
     */
    public LocalDateTime depTime() {
        return legs.getFirst().depTime();
    }

    /**
     * returns arrival time of a leg
     * @return arrival time of a leg
     */
    public LocalDateTime arrTime() {
        return legs.getLast().arrTime();
    }

    /**
     * returns the duration of a leg
     * @return the duration of a leg
     */
    public Duration duration() {
        return Duration.between(depTime(), arrTime());
    }

    /**
     * interface to represent a step of the journey, it can be using transports or walking
     */
    public sealed interface Leg {

        /**
         * returns the departure stop of a leg
         * @return the departure stop of a leg
         */
        Stop depStop();

        /**
         * returns the departure time of a leg
         * @return the departure time of a leg
         */
        LocalDateTime depTime();

        /**
         * returns the arrival stop of a leg
         * @return the arrival stop of a leg
         */
        Stop arrStop();

        /**
         * returns arrival time of a leg
         * @return arrival time of a leg
         */
        LocalDateTime arrTime();

        /**
         * returns the intermediate stops of a leg
         * @return the intermediate stops of a leg
         */
        List<IntermediateStop> intermediateStops();

        /**
         * returns the duration of a leg
         * @return the duration of a leg
         */
        default Duration duration() {
            return Duration.between(depTime(), arrTime());
        }

        /**
         * To know if a Leg is Transport of Foot, returns True for Transport and False for Foot
         *
         * @return True for Transport and False for Foot
         */
        boolean legType();

        /**
         * class to represent an Intermediate Stop during a step(a leg) of the journey
         *
         * @param stop    the stop itself
         * @param arrTime the time of the arrival in the stop
         * @param depTime the time of the departure from the stop
         */
        record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime) {

            /**
             * a compact constructor to check that the stop is not null and that the times are
             * coherent
             */
            public IntermediateStop {
                Objects.requireNonNull(stop);
                checkArgument(!depTime.isBefore(arrTime));
            }

        }

        /**
         * Class to represent a leg using Transports
         *
         * @param depStop           the departure stop
         * @param depTime           the departure time
         * @param arrStop           the arrival stop
         * @param arrTime           the arrival time
         * @param intermediateStops the intermediate stops
         * @param vehicle           the Vehicle(Transport) used
         * @param route             the name of the route taken
         * @param destination       the destination that the Transport is heading to
         */
        record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime,
                         List<IntermediateStop> intermediateStops,
                         Vehicle vehicle, String route, String destination) implements Leg {

            /**
             * Checks that the parameters are not null and that the times are coherent
             */
            public Transport {
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(depTime);
                Objects.requireNonNull(arrStop);
                Objects.requireNonNull(arrTime);
                Objects.requireNonNull(vehicle);
                Objects.requireNonNull(route);
                Objects.requireNonNull(destination);
                checkArgument(!arrTime.isBefore(depTime));

                intermediateStops = List.copyOf(intermediateStops);

            }

            @Override
            public boolean legType() {
                return true;
            }
        }

        /**
         * Class to represent a leg of walking
         *
         * @param depStop the departure stop
         * @param depTime the departure time
         * @param arrStop the arrival stop
         * @param arrTime the arrival time
         */
        record Foot(Stop depStop, LocalDateTime depTime, Stop arrStop,
                    LocalDateTime arrTime) implements Leg {

            /**
             * checks that the parameters are not null and that the times are coherent
             */
            public Foot {
                List.of(depStop, depTime, arrStop, arrTime).forEach(Objects::requireNonNull);
                checkArgument(!arrTime.isBefore(depTime));
            }

            /**
             * @return True if it is a transfer and False if it is a walk to another transport
             * station
             */
            public boolean isTransfer() {
                return depStop.name().equals(arrStop.name());
            }

            /**
             * @return an empty list because a Foot Leg never has intermediate stops
             */
            @Override
            public List<IntermediateStop> intermediateStops() {
                return Collections.emptyList();
            }

            @Override
            public boolean legType() {
                return false;
            }

        }
    }

    /**
     * Checks that Foot and Transport Legs alternate in the journey
     * Checks that the Stops and Times are coherent
     */
    public Journey {
        legs = List.copyOf(legs);
        checkArgument(!legs.isEmpty());
        legs.forEach(Objects::requireNonNull);

        for (int i = 1; i < legs.size(); i++) {
            Leg current = legs.get(i);
            Leg previous = legs.get(i - 1);
            checkArgument(!(current.depTime()).
                    isBefore(previous.arrTime()));

            checkArgument((current.depStop().name())
                    .equals(previous.arrStop().name()));

            if (current.legType()) checkArgument(!previous.legType());
            else checkArgument(previous.legType());
        }
    }

}
