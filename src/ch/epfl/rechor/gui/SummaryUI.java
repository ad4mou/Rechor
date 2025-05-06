package ch.epfl.rechor.gui;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;

import javafx.scene.control.Cell;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;

import java.time.LocalTime;
import java.util.List;

public record SummaryUI(Node rootNode, ObservableValue<Journey> selectedJourneyO) {

    public static SummaryUI create(ObservableValue<List<Journey>> journeysO, ObservableValue<LocalTime> time) {

        ListView view = new ListView();
        view.getStylesheets().add("summary.css");

        view.setCellFactory(j -> new JourneyListCell());

        SimpleObjectProperty<Journey> selectedJourney = new SimpleObjectProperty(null);
        journeysO.subscribe((List<Journey> journeys) -> {
            view.getItems().addAll(journeys);
            int selJourneyId = view.getSelectionModel().getSelectedIndex();

            if (selJourneyId == -1) selectedJourney.set(null);
            else selectedJourney.set(journeys.get(selJourneyId));

        });
        return new SummaryUI(view, selectedJourney);


    }

}
