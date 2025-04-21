package ch.epfl.rechor.gui;

import ch.epfl.rechor.journey.Journey;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.layout.StackPane;
/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public record DetailUI(Node rootNode) {
    public static DetailUI create(ObservableValue<Journey> observable) {
        //Cree la base le truuc en hait de la pyramide
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.getStylesheets().add("detail.css");
        StackPane stackPane = new StackPane();
        VBox mainVBox = new VBox();


        //Truc precis pour le cas aucun voyage
        VBox noJourneyVBox = new VBox();
        noJourneyVBox.setId("no-journey");
        Text noJourneyText = new Text("Aucun voyage");
        noJourneyVBox.getChildren().add(noJourneyText);
        mainVBox.getChildren().add(noJourneyVBox);

        // StackPane pour les legs
        StackPane stepsStackPane = new StackPane();
        stepsStackPane.setId("annotations");
        Pane annotationsPane = new Pane();
        annotationsPane.setId("annotations");
        GridPane stepsGridPane = new GridPane();
        stepsGridPane.setId("legs");
        stepsStackPane.getChildren().addAll(annotationsPane, stepsGridPane);
        mainVBox.getChildren().add(stepsStackPane);


        // rend visible en fonction de si il y a jounrey ou pas
        boolean hasJourney = (observable.getValue() != null);
        noJourneyVBox.setVisible(!hasJourney);
        stepsStackPane.setVisible(hasJourney);
        //ajout final
        stackPane.getChildren().add(mainVBox);
        scrollPane.setContent(stackPane);

        return new DetailUI(scrollPane);
    }
}
