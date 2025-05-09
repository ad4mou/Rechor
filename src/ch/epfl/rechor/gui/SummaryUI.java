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

/**
 * It summarises a list of journeys. It displays the journeys in a
 * ListView using JourneyListCell
 *
 * @param rootNode         the root node of the summary UI
 * @param selectedJourneyO an observable value representing the currently selected journey
 */
public record SummaryUI(Node rootNode, ObservableValue<Journey> selectedJourneyO) {

    /**
     * Creates a new SummaryUI from an observable list of journeys and a current time.
     * The list view is styled with the "summary.css" stylesheet.
     *
     * @param journeysO an observable value of the list of available journeys
     * @param time      an observable value representing the current time
     * @return a new SummaryUI instance with a populated and styled list view
     */
    public static SummaryUI create(ObservableValue<List<Journey>> journeysO, ObservableValue<LocalTime> time) {

        ListView<Journey> view = new ListView<>();
        view.getStylesheets().add("summary.css");

        view.setCellFactory(j -> new JourneyListCell());

        SimpleObjectProperty<Journey> selectedJourney = new SimpleObjectProperty<>(null);
        journeysO.subscribe((List<Journey> journeys) -> {
            view.getItems().addAll(journeys);
            int selJourneyId = view.getSelectionModel().getSelectedIndex();

            if (selJourneyId == -1) selectedJourney.set(null);
            else selectedJourney.set(journeys.get(selJourneyId));

        });
        return new SummaryUI(view, selectedJourney);


    }

}
