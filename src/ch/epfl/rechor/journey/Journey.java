package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record Journey(List<Leg> legs) {

    public sealed interface Leg {
        Stop depStop();
        LocalDateTime depTime();
        Stop arrStop();
        LocalDateTime arrTime();
        List<IntermediateStop> intermediateStops();
        default Duration duration() {
            return Duration.between(depTime(), arrTime());
        }

        //To know if a Leg is Transport of Foot
        boolean legType();


        record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime) {
            public IntermediateStop {
                Objects.requireNonNull(stop);
                Preconditions.checkArgument(!depTime.isBefore(arrTime));

            }

        }

        record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime, List<IntermediateStop>
                intermediateStops, Vehicle vehicle, String route, String destination) implements Leg  {
            public Transport {
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(depTime);
                Objects.requireNonNull(arrStop);
                Objects.requireNonNull(arrTime);
                Objects.requireNonNull(vehicle);
                Objects.requireNonNull(route);
                Objects.requireNonNull(destination);
                Preconditions.checkArgument(!arrTime.isBefore(depTime));

                intermediateStops = List.copyOf(intermediateStops);

            }
            @Override
            public boolean legType() {
                return true;
            }
        }

        record Foot(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime) implements Leg{
            public Foot {
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(depTime);
                Objects.requireNonNull(arrStop);
                Objects.requireNonNull(arrTime);
                Preconditions.checkArgument(!arrTime.isBefore(depTime));
            }
            public boolean isTransfer() {
                return depStop.name().equals(arrStop.name());
            }
            @Override
            public boolean legType() {
                return false;
            }

            @Override
            public List<IntermediateStop> intermediateStops() {
                return Collections.emptyList();
            }

        }
    }

    public Journey {
        legs = List.copyOf(legs);
        if (legs.size() == 0) throw new IllegalArgumentException();
        for (int i = 1; i < legs.size(); i++) {

            Preconditions.checkArgument(!(legs.get(i-1).arrTime()).isAfter(legs.get(i).depTime()));
            Preconditions.checkArgument((legs.get(i).depStop()).equals(legs.get(i-1).arrStop()));
            //Risque que ca marche pas ici a cause du equals

            if (legs.get(i).legType()) Preconditions.checkArgument(!legs.get(i-1).legType());
            else Preconditions.checkArgument(legs.get(i-1).legType());
            //Ca devrait marcher pour check que ca alterne


        }

    }

    public Stop depStop() {
        return legs.getFirst().depStop();
    }

    public Stop arrStop() {
        return legs.getLast().arrStop();
    }

    public LocalDateTime depTime() {
        return legs.getFirst().depTime();
    }

    public LocalDateTime arrTime() {
        return legs.getLast().arrTime();
    }

    public Duration duration() {
        return Duration.between(depTime(), arrTime());
    }

}
