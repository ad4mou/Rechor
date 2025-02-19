package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record Journey(List<Leg> legs) {
    public Journey {
        legs = List.copyOf(legs);
        if (legs.size() == 0) throw new IllegalArgumentException();
        for (int i = 1; i < legs.size() - 1; i++) {
            if (depTime().isBefore(arrTime())) throw new IllegalArgumentException();
            if (!arrStop().equals(depStop())) throw new IllegalArgumentException();
            //if pour verifier que ca alterne jsp pas comment faire
        }

    }

    Stop depStop() {
       return legs.getFirst().depStop();
    }

    Stop arrStop() {
        return legs.getLast().arrStop();
    }

    LocalDateTime depTime() {
        return legs.getFirst().depTime();
    }

    LocalDateTime arrTime() {
        return legs.getLast().arrTime();
    }

    Duration duration() {
        return Duration.between(arrTime(), arrTime());
    }


    public interface Leg {
        Stop depStop();
        LocalDateTime depTime();
        Stop arrStop();
        LocalDateTime arrTime();
        List<IntermediateStop> intermediateStops();
        default Duration duration() {
            return Duration.between(depTime(), arrTime());
        }



        public record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime){
            public IntermediateStop {
                Objects.requireNonNull(stop, "L'arrêt ne peut pas être null.");
                Objects.requireNonNull(depTime, "L'heure de départ ne peut pas être null.");
                Objects.requireNonNull(arrTime, "L'heure d'arrive ne peut pas être null.");
                Preconditions.checkArgument(!arrTime.isBefore(depTime));

            }
        }

        public record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime, List<IntermediateStop> intermediateStops, Vehicle vehicle, String route, String destination) implements Leg  {
            public Transport {
                Objects.requireNonNull(depStop, "L'arrêt de départ ne peut pas être null.");
                Objects.requireNonNull(depTime, "L'heure de départ ne peut pas être null.");
                Objects.requireNonNull(arrStop, "L'arrêt d'arrivée ne peut pas être null.");
                Objects.requireNonNull(arrTime, "L'heure d'arrivée ne peut pas être null.");
                Objects.requireNonNull(vehicle, "Le véhicule ne peut pas être null.");
                Objects.requireNonNull(route, "La ligne de transport ne peut pas être null.");
                Objects.requireNonNull(destination, "La destination ne peut pas être null.");
                Preconditions.checkArgument(!arrTime.isBefore(depTime));

                intermediateStops = List.copyOf(intermediateStops);

            }
        }

        public record Foot(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime) implements Leg{
            public Foot {
                Objects.requireNonNull(depStop, "L'arrêt de départ ne peut pas être null.");
                Objects.requireNonNull(depTime, "L'heure de départ ne peut pas être null.");
                Objects.requireNonNull(arrStop, "L'arrêt d'arrivée ne peut pas être null.");
                Objects.requireNonNull(arrTime, "L'heure d'arrivée ne peut pas être null.");
                Preconditions.checkArgument(!arrTime.isBefore(depTime));
            }
            public boolean isTransfer() {
                boolean equals = depStop.equals(arrStop);
                return equals;
            }

            @Override
            public List<IntermediateStop> intermediateStops() {
                return Collections.emptyList();
            }

            //EST CE QUE CA DOIT IMPLEMENT LEGS ???????
        }
    }
}
