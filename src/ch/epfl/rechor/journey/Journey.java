package ch.epfl.rechor.journey;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public record Journey(List<Leg> legs) {
    public Journey{
        legs = List.copyOf(legs);
        if (legs.size() == 0) throw new IllegalArgumentException();
        for (int i = 1; i < legs.size()-1; i++) {
            if (depTime().isBefore(arrTime())) throw new IllegalArgumentException();
            if (!arrStop().equals(depStop())) throw new IllegalArgumentException();
            //if pour verifier que ca alterne jsp pas comment faire
        }

    }
    Stop depStop(){
        return null;
    };
    Stop arrStop(){};
    LocalDateTime depTime(){};
    LocalDateTime arrTime(){};
    Duration duration(){};
    public interface Leg {
        Stop depStop() {return null;}
        LocalDateTime depTime(){};
        Stop arrStop(){};
        LocalDateTime arrTime(){};
        List<IntermediateStop> intermediateStops(){};
        default Duration duration(){};
        public record IntermediateStop() {
        }
        public record Transport(){}
        public record Foot(){}
    }}
