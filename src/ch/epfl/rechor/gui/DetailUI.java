package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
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
        scrollPane.setId("detail");
        scrollPane.getStylesheets().add("detail.css");

        StackPane stackPane = new StackPane();
        scrollPane.setContent(stackPane);
        VBox mainVBox = new VBox();
        stackPane.getChildren().add(mainVBox);


        // if there is no journey
        VBox noJourneyVBox = new VBox();
        noJourneyVBox.setId("no-journey");
        Text noJourneyText = new Text("Aucun voyage");
        noJourneyVBox.getChildren().add(noJourneyText);
        mainVBox.getChildren().add(noJourneyVBox);



        // StackPane for anntoations and legs
        StackPane stepsStackPane = new StackPane();
        Pane stepsPane = new Pane();
        stepsPane.setId("annotations");
        stepsStackPane.getChildren().add(stepsPane);
        GridPaneUpdate lines = new GridPaneUpdate();//es cerels
        lines.setId("lines");
        stepsPane.getChildren().addAll(lines);
        lines.setMouseTransparent(true); //reponse stacjoverflow pour eviter bug
        Pane annotationsPane = new Pane();
        annotationsPane.setId("annotations");
        GridPaneUpdate stepsGridPane = new GridPaneUpdate();
        stepsGridPane.setId("legs");
        stepsPane.getChildren().addAll(annotationsPane, stepsGridPane);
        mainVBox.getChildren().add(stepsStackPane);

        HBox hBox = new HBox();
        hBox.setId("buttons");
        mainVBox.getChildren().add(hBox);
        mainVBox.setAlignment(Pos.CENTER);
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
                        GridPaneUpdate.setColumnIndex(text, 2);
                        GridPaneUpdate.setRowIndex(text, currentRow);
                        GridPaneUpdate.setColumnSpan(text, 2);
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


                        GridPaneUpdate.setConstraints(depTime, 0, currentRow);
                        GridPaneUpdate.setConstraints(depCircle, 1, currentRow);
                        GridPaneUpdate.setConstraints(depStation, 2, currentRow);
                        GridPaneUpdate.setConstraints(depPlatform, 3, currentRow);

                        stepsGridPane.getChildren().addAll(depTime, depCircle, depStation, depPlatform);

                        ImageView vehicleIcon = new ImageView(VehicleIcons.iconFor(transport.vehicle()));
                        vehicleIcon.setFitWidth(31);
                        vehicleIcon.setFitHeight(31);

                        Text destination = new Text(FormatterFr.formatRouteDestination(transport));

                        GridPaneUpdate.setConstraints(vehicleIcon, 0, currentRow + 1);
                        GridPaneUpdate.setConstraints(destination, 2, currentRow + 1);
                        GridPaneUpdate.setColumnSpan(destination, 2);

                        GridPaneUpdate.setValignment(vehicleIcon, VPos.CENTER);


                        stepsGridPane.getChildren().addAll(vehicleIcon, destination);

                        int lineCount = 3;

                        //  arr int
                        if (!transport.intermediateStops().isEmpty()) {
                            GridPaneUpdate grid = new GridPaneUpdate();

                            int row = 0;
                            for (Journey.Leg.IntermediateStop stop : transport.intermediateStops()) {
                                Text arrivalTime = new Text(FormatterFr.formatTime(stop.arrTime()));
                                Text departureTime = new Text(FormatterFr.formatTime(stop.depTime()));
                                Text stationName = new Text(stop.stop().name());

                                GridPaneUpdate.setConstraints(arrivalTime, 0, row);
                                GridPaneUpdate.setConstraints(departureTime, 1, row);
                                GridPaneUpdate.setConstraints(stationName, 2, row);

                                grid.getChildren().addAll(arrivalTime, departureTime, stationName);

                                row++;


                            }
                            TitledPane accordion = new TitledPane(
                                    transport.intermediateStops().size() + " arrêt(s), " + FormatterFr.formatDuration(transport.duration()),
                                    grid);
                            Accordion accordion2 = new Accordion(accordion);
                            GridPaneUpdate.setConstraints(accordion2, 2, currentRow + 2);
                            GridPaneUpdate.setColumnSpan(accordion2, 2);


                            stepsGridPane.getChildren().add(accordion2);
                            GridPaneUpdate.setConstraints(grid, 2, currentRow + 2);
                            GridPaneUpdate.setColumnSpan(grid, 2);
                            grid.getStyleClass().add("intermediate-stops");
                            stepsGridPane.getChildren().add(grid);

                            lineCount = 4;
                            grid.setVgap(0);  // No vertical gap between rows
                            grid.setHgap(0);  // No horizontal gap between columns

                        }

                        // arrive
                        Text arrTime = new Text(FormatterFr.formatTime(transport.arrTime()));
                        Circle arrCircle = new Circle(3);
                        Text arrStation = new Text(transport.arrStop().name());
                        Text arrPlatform;
                        if (transport.arrStop().platformName().isEmpty()) {
                            arrPlatform = new Text(transport.arrStop().platformName());
                        } else arrPlatform = new Text("voie " + transport.arrStop().platformName());

                        GridPaneUpdate.setConstraints(arrTime, 0, currentRow + lineCount - 1);
                        GridPaneUpdate.setConstraints(arrCircle, 1, currentRow + lineCount - 1);
                        GridPaneUpdate.setConstraints(arrStation, 2, currentRow + lineCount - 1);
                        GridPaneUpdate.setConstraints(arrPlatform, 3, currentRow + lineCount - 1);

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
            hBox.getChildren().add(calendarButton);


        }


        // rend visible en fonction de si il y a jounrey ou pas
        boolean hasJourney = (observable.getValue() != null);
        noJourneyVBox.setVisible(!hasJourney);
        stepsStackPane.setVisible(hasJourney);
        //ajout final
        scrollPane.setContent(stackPane);

        return new DetailUI(scrollPane);
    }

}
