package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;

import java.time.LocalDate;
import java.time.LocalTime;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public record QueryUI(Node rootNode, ObservableValue<String> depStopO,
                      ObservableValue<String> arrStopO, ObservableValue<LocalDate> dateO,
                      ObservableValue<LocalTime> timeO) {

    public static QueryUI create(StopIndex stopIndex){



        return null;
    }

}
