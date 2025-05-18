package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.journey.Journey.Leg.*;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import ch.epfl.rechor.journey.Stop;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.util.Pair;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents the part of the graphic interface that shows the details of the journey
 * @param rootNode the node at the root of DetailUI's the scene graph
 */
public record DetailUI(Node rootNode) {

    /**
     * @param journeyO the journey to show
     * @return a scene graph of DetailUI showing the given journey
     */
    public static DetailUI create(ObservableValue<Journey> journeyO) {


        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setId("detail");
        scrollPane.getStylesheets().add("detail.css");

        StackPane stackPane = new StackPane();
        scrollPane.setContent(stackPane);

        VBox mainVBox = new VBox();
        add(stackPane, mainVBox);

        // if there is no journey
        VBox noJourneyVBox = new VBox();
        noJourneyVBox.setId("no-journey");

        Text noJourneyText = new Text("Aucun voyage");
        add(noJourneyVBox, noJourneyText);
        add(stackPane, noJourneyVBox);


        // StackPane for annotations and legs
        StackPane stepsStackPane = new StackPane();
        Pane pane = new Pane();
        pane.setId("annotations");
        add(stepsStackPane, pane);


        List<Pair<Circle, Circle>> connections = new ArrayList<>();

        GridPane stepsGridPane = new GridPane() {
            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                pane.getChildren().clear();

                for (Pair<Circle, Circle> connection : connections) {
                    Bounds startBound = connection.getKey().getBoundsInParent();
                    Bounds endBound = connection.getValue().getBoundsInParent();
                    Line line = new Line(startBound.getCenterX(), startBound.getCenterY(), 
                                            endBound.getCenterX(), endBound.getCenterY());
                    line.setStroke(Color.RED);
                    line.setStrokeWidth(2);
                    pane.getChildren().add(line);
                }
            }
        };

        stepsGridPane.setId("legs");

        addAll(stepsStackPane, stepsGridPane);
        add(mainVBox, stepsStackPane);

        HBox hBox = new HBox();
        hBox.setId("buttons");
        add(mainVBox, hBox);

        mainVBox.setAlignment(Pos.CENTER);
        hBox.setAlignment(Pos.CENTER);

        ObservableValue<Boolean> hasJourney = Bindings.createBooleanBinding(
                ()  -> journeyO.getValue() != null, journeyO);
        hasJourney.subscribe(b -> {
            noJourneyVBox.setVisible(!b);
            stepsStackPane.setVisible(b);
        });

        journeyO.subscribe(journey -> {
            stepsGridPane.getChildren().clear();
            hBox.getChildren().clear();
            connections.clear();

            //creation des legs
            if (hasJourney.getValue()) {
                int currentRow = 0;

                for (Leg leg : journey.legs()) {
                    switch (leg) {
                        case Foot foot -> {
                            foot(foot, currentRow, stepsGridPane);
                            currentRow += 1;
                        }

                        case Transport transport -> {

                            //Line 1
                            Text depTime = new Text(FormatterFr.formatTime(transport.depTime()));
                            depTime.getStyleClass().add("departure");
                            GridPane.setConstraints(depTime, 0, currentRow);

                            Circle depCircle = new Circle(3);
                            GridPane.setConstraints(depCircle, 1, currentRow);

                            Stop stop = transport.depStop();
                            Text depStation = new Text(stop.name());
                            GridPane.setConstraints(depStation, 2, currentRow);

                            Text depPlatform = new Text(FormatterFr.formatPlatformName(stop));

                            depPlatform.getStyleClass().add("departure");

                            GridPane.setConstraints(depPlatform, 3, currentRow);
                            addAll(stepsGridPane, depTime, depCircle, depStation, depPlatform);

                            //Line 2
                            currentRow++;
                            ImageView vehicleIcon = new ImageView(VehicleIcons.iconFor(transport.vehicle()));
                            vehicleIcon.setFitWidth(31);
                            vehicleIcon.setFitHeight(31);

                            Text destination = new Text(FormatterFr.formatRouteDestination(transport));

                            GridPane.setConstraints(vehicleIcon, 0, currentRow);
                            GridPane.setConstraints(destination, 2, currentRow);
                            GridPane.setColumnSpan(destination, 2);

                            GridPane.setValignment(vehicleIcon, VPos.CENTER);


                            addAll(stepsGridPane, vehicleIcon, destination);

                            //  intermediate stops
                            List<Journey.Leg.IntermediateStop> intStops = transport.intermediateStops();
                            if (!intStops.isEmpty()) {
                                GridPane.setRowSpan(vehicleIcon, 2);

                                GridPane grid = intStops(intStops);
                                grid.getStyleClass().add("intermediate-stops");
                                grid.setVgap(0);  // No vertical gap between rows
                                grid.setHgap(0);  // No horizontal gap between columns

                                String arret = intStops.size() == 1 ? " arrêt, " : " arrêts, ";
                                TitledPane a = new TitledPane(intStops.size() + arret +
                                        FormatterFr.formatDuration(transport.duration()), grid);

                                currentRow++;
                                Accordion accordion = new Accordion(a);
                                GridPane.setConstraints(accordion, 2, currentRow);
                                GridPane.setColumnSpan(accordion, 2);

                                add(stepsGridPane, accordion);
                            }

                            // arrival
                            Text arrTime = new Text(FormatterFr.formatTime(transport.arrTime()));
                            Circle arrCircle = new Circle(3);
                            Stop arrStop = transport.arrStop();
                            Text arrStation = new Text(arrStop.name());
                            Text arrPlatform = new Text(FormatterFr.formatPlatformName(arrStop));

                            currentRow++;
                            GridPane.setConstraints(arrTime, 0, currentRow);
                            GridPane.setConstraints(arrCircle, 1, currentRow);
                            GridPane.setConstraints(arrStation, 2, currentRow);
                            GridPane.setConstraints(arrPlatform, 3, currentRow);

                            addAll(stepsGridPane, arrTime, arrCircle, arrStation, arrPlatform);

                            connections.add(new Pair<>(depCircle, arrCircle));

                            //for next leg
                            currentRow++;
                        }
                    }
                }

                add(hBox, mapButton(journey));
                add(hBox, calendarButton(journey));
            }

        });

        scrollPane.setContent(stackPane);

        return new DetailUI(scrollPane);
    }

    /**
     * @param journey the journey to represent
     * @return the button that leads to a map representation of the Journey
     */
    private static Button mapButton(Journey journey){
        Button mapButton = new Button("Carte");
        mapButton.setOnAction(e -> {
            try {
                String scheme = "https";
                String authority = "umap.osm.ch";
                String path = "/fr/map";
                String request = "data=" + JourneyGeoJsonConverter.toGeoJson(journey);
                Desktop.getDesktop().browse(
                                new URI(scheme, authority, path, request, null));
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            } catch (URISyntaxException ex) {
                throw new RuntimeException(ex);
            }
        });
        return mapButton;
    }

    /**
     * @param journey the journey to save
     * @return the button to save the journey in iCalendar format
     */
    private static Button calendarButton(Journey journey) {
        Button calendarButton = new Button("Calendrier");
        calendarButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("iCalendar");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("iCalendar", "*.ics"));
            String defaultFileName = "voyage_" + journey.depTime().toLocalDate() + ".ics";
            fileChooser.setInitialFileName(defaultFileName);

            File selectedFile = fileChooser.showSaveDialog(null);
            if (selectedFile != null) {
                try {
                    String icalContent = JourneyIcalConverter.toIcalendar(journey);
                    Files.writeString(selectedFile.toPath(), icalContent);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
        return calendarButton;
    }

    //useful methods to clean the code

    private static <E extends Pane> void add(E parent, Node node) {
        parent.getChildren().add(node);
    }

    private static <E extends Pane> void addAll(E parent, Node... nodes) {
        parent.getChildren().addAll(nodes);

    }

    private static void foot(Journey.Leg.Foot foot, int row, GridPane grid) {
        Text text = new Text(FormatterFr.formatLeg(foot));
        GridPane.setColumnIndex(text, 2);
        GridPane.setRowIndex(text, row);
        GridPane.setColumnSpan(text, 2);
        add(grid, text);
    }

    private static GridPane intStops(List<Journey.Leg.IntermediateStop> intStops) {
        GridPane grid = new GridPane();
        for (int i = 0; i < intStops.size(); i++) {
            Journey.Leg.IntermediateStop intStop = intStops.get(i);

            Text arrivalTime = new Text(FormatterFr.formatTime(intStop.arrTime()));
            Text departureTime = new Text(FormatterFr.formatTime(intStop.depTime()));
            Text stationName = new Text(intStop.stop().name());

            GridPane.setConstraints(arrivalTime, 0, i);
            GridPane.setConstraints(departureTime, 1, i);
            GridPane.setConstraints(stationName, 2, i);

            addAll(grid, arrivalTime, departureTime, stationName);

        }
        return grid;
    }
}
