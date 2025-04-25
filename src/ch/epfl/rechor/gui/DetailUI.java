package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */


public record DetailUI(Node rootNode) {
    public static DetailUI create(ObservableValue<Journey> observable) {
        //Cree la base le truuc en haut de la pyramide
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.getStylesheets().add("detail.css");

        StackPane stackPane = new StackPane();
        VBox mainVBox = new VBox();


        // if there is no journey
        VBox noJourneyVBox = new VBox();
        noJourneyVBox.setId("no-journey");
        Text noJourneyText = new Text("Aucun voyage");
        noJourneyVBox.getChildren().add(noJourneyText);
        mainVBox.getChildren().add(noJourneyVBox);


        // StackPane for anntoations and legs
        StackPane stepsStackPane = new StackPane();
        stepsStackPane.setId("annotations");
        GridPaneUpdate lines = new GridPaneUpdate();//es cerels
        lines.setId("lines");
        stepsStackPane.getChildren().addAll(lines);
        lines.setMouseTransparent(true); //reponse stacjoverflow pour eviter bug
        Pane annotationsPane = new Pane();
        annotationsPane.setId("annotations");
        GridPane stepsGridPane = new GridPane();
        stepsGridPane.setId("legs");
        stepsStackPane.getChildren().addAll(annotationsPane, stepsGridPane);
        mainVBox.getChildren().add(stepsStackPane);

        HBox hBox = new HBox();
        hBox.setId("hbox");
        mainVBox.getChildren().add(hBox);
        hBox.setAlignment(Pos.CENTER);
        // a la fin car ordre importnat


        //creation des legs
        if (observable.getValue() != null) {
            Journey journey = observable.getValue();
            int currentRow = 0;

            for (Journey.Leg leg : journey.legs()) {
                switch (leg) {
                    case Journey.Leg.Foot foot -> {
                        // etape a pied  une seul ligne
                        Text text = new Text(FormatterFr.formatLeg((Journey.Leg.Foot) foot));
                        GridPane.setColumnIndex(text, 2);
                        GridPane.setRowIndex(text, currentRow);
                        GridPane.setColumnSpan(text, 2);
                        stepsGridPane.getChildren().add(text);

                        currentRow += 1;
                    }
                    case Journey.Leg.Transport transport -> {
                        //cas pou transport
                        Text depTime = new Text(FormatterFr.formatTime(transport.depTime()));
                        depTime.getStyleClass().add("departure");
                        Circle depCircle = new Circle(3);
                        Text depStation = new Text(transport.depStop().name());
                        Text depPlatform = new Text(transport.depStop().platformName());
                        if (!transport.depStop().platformName().isEmpty()) {
                            depPlatform = new Text("voie " + transport.depStop().platformName());
                            // mettre en gras donc texte style methode donnne sur stacjoverfloz
                            depPlatform.setStyle("-fx-font-weight: bold;");
                        }


                        GridPane.setConstraints(depTime, 0, currentRow);
                        GridPane.setConstraints(depCircle, 1, currentRow);
                        GridPane.setConstraints(depStation, 2, currentRow);
                        GridPane.setConstraints(depPlatform, 3, currentRow);

                        stepsGridPane.getChildren().addAll(depTime, depCircle, depStation, depPlatform);

                        ImageView vehicleIcon = new ImageView(VehicleIcons.iconFor(transport.vehicle()));
                        vehicleIcon.setFitWidth(31);
                        vehicleIcon.setFitHeight(31);

                        Text destination = new Text(FormatterFr.formatRouteDestination(transport));

                        GridPane.setConstraints(vehicleIcon, 0, currentRow + 1);
                        GridPane.setConstraints(destination, 2, currentRow + 1);
                        GridPane.setColumnSpan(destination, 2);

                        stepsGridPane.getChildren().addAll(vehicleIcon, destination);

                        int lineCount = 3;

                        //  arr int
                        if (!transport.intermediateStops().isEmpty()) {
                            GridPane grid = new GridPane();

                            int row = 0;
                            for (Journey.Leg.IntermediateStop stop : transport.intermediateStops()) {
                                Text arrivalTime = new Text(FormatterFr.formatTime(stop.arrTime()));
                                Text departureTime = new Text(FormatterFr.formatTime(stop.depTime()));
                                Text stationName = new Text(stop.stop().name());

                                GridPane.setConstraints(arrivalTime, 0, row);
                                GridPane.setConstraints(departureTime, 1, row);
                                GridPane.setConstraints(stationName, 2, row);

                                grid.getChildren().addAll(arrivalTime, departureTime, stationName);

                                row++;
                            }
                            TitledPane accordion = new TitledPane(
                                    transport.intermediateStops().size() + " arrêt(s), " + FormatterFr.formatDuration(transport.duration()),
                                    grid);
                            Accordion accordion2 = new Accordion(accordion);
                            GridPane.setConstraints(accordion2, 2, currentRow + 2);
                            GridPane.setColumnSpan(accordion2, 2);

                            stepsGridPane.getChildren().add(accordion2);
                            GridPane.setConstraints(grid, 2, currentRow + 2);
                            GridPane.setColumnSpan(grid, 2);
                            grid.getStyleClass().add("intermediate-stops");
                            stepsGridPane.getChildren().add(grid);

                            lineCount = 4;
                        }

                        // arrive
                        Text arrTime = new Text(FormatterFr.formatTime(transport.arrTime()));
                        Circle arrCircle = new Circle(3);
                        Text arrStation = new Text(transport.arrStop().name());
                        Text arrPlatform;
                        if (transport.arrStop().platformName().isEmpty()) {
                            arrPlatform = new Text(transport.arrStop().platformName());
                        } else arrPlatform = new Text("voie " + transport.arrStop().platformName());

                        GridPane.setConstraints(arrTime, 0, currentRow + lineCount - 1);
                        GridPane.setConstraints(arrCircle, 1, currentRow + lineCount - 1);
                        GridPane.setConstraints(arrStation, 2, currentRow + lineCount - 1);
                        GridPane.setConstraints(arrPlatform, 3, currentRow + lineCount - 1);

                        stepsGridPane.getChildren().addAll(arrTime, arrCircle, arrStation, arrPlatform);

                        currentRow += lineCount;

                        lines.addConnection(depCircle, arrCircle);


                    }
                }

            }

            Button mapButton = new Button("Carte");
            mapButton.setOnAction(e -> {
                //Map
                String scheme = "https";
                String authority = "umap.osm.ch";
                String acces = "/fr/map";

                String request = "data=" + JourneyGeoJsonConverter.toGeoJson(journey);
                URI map = null;
                try {
                    map = new URI(scheme, authority, acces, request, null);
                    System.out.println(JourneyGeoJsonConverter.toGeoJson(journey));
                    System.out.println(map);
                } catch (URISyntaxException ex) {
                }
                try {
                    Desktop.getDesktop().browse(map);
                } catch (IOException ex) {
                }
            });
            mapButton.setAlignment(Pos.CENTER_LEFT);
            hBox.getChildren().add(mapButton);

            //Calandar
            Button calendarButton = new Button("Calendrier");
            calendarButton.setOnAction(e -> {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("iCalendar");
                fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("iCalendar", "*.ics"));
                String defaultFileName = "voyage_" + journey.legs().get(0).depTime().toLocalDate() + ".ics";
                fileChooser.setInitialFileName(defaultFileName);

                File selectedFile = fileChooser.showSaveDialog(null);//stack overflow pour eviter des bugs a d annulation
                if (selectedFile != null) {
                    try {
                        String icalContent = JourneyIcalConverter.toIcalendar(journey);
                        Files.writeString(selectedFile.toPath(), icalContent);

                    } catch (IOException j) {
                    }
                }
            });
            calendarButton.setAlignment(Pos.CENTER_RIGHT);
            hBox.getChildren().add(calendarButton);
            hBox.setAlignment(Pos.CENTER);


        }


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
