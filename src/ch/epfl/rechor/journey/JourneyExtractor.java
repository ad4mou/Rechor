package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;

import java.util.Comparator;
import java.util.List;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public class JourneyExtractor {
    private JourneyExtractor(){}
    public List<Journey> journeys(Profile profile, int depStationId){

        int arrStationId = profile.arrStationId();


        ParetoFront pf = profile.forStation(depStationId);
        pf.forEach((long criteria) -> {
            int payload = PackedCriteria.payload(criteria);
            int liaison = Bits32_24_8.unpack24(payload);
            int arretInt = Bits32_24_8.unpack8(payload);



        });
        List<Journey> journeys = null;
        journeys.sort(Comparator
                .comparing(Journey::depTime)
                .thenComparing(Journey::arrTime));


    }
}
