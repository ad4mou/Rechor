package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.journey.Journey.Leg.*;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import ch.epfl.rechor.journey.Stop;

import javafx.beans.binding.Bindings;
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

import static ch.epfl.rechor.gui.JavaFXUtils.*;


/**
 * represents the part of the graphic interface that shows the details of the journey
 *
 * @param rootNode the node at the root of DetailUI's the scene graph
 *
 * @author: Adam Damou (391907)
 * @author: Sacha Barnave-Gaffney (391280)
 */
public record DetailUI(Node rootNode) {
    private static final double ICON_SIZE = 31;
    private static final double CIRCLE_RADIUS = 3;

    /**
     * @param journeyO the journey to show
     * @return a scene graph of DetailUI showing the given journey
     */
    public static DetailUI create(ObservableValue<Journey> journeyO) {

        //Creation of JavaFX layout
        ScrollPane scrollPane = withSheetsAndId(new ScrollPane(), "detail.css", "detail");
        StackPane stackPane = new StackPane();
        scrollPane.setContent(stackPane);

        VBox mainVBox = new VBox();
        add(stackPane, mainVBox);

        // if there is no journey
        VBox noJourneyVBox = withId(new VBox(), "no-journey");

        Text noJourneyText = new Text("Aucun voyage");

        add(noJourneyVBox, noJourneyText);
        add(stackPane, noJourneyVBox);

        // StackPane for annotations and legs
        StackPane stepsStackPane = new StackPane();
        Pane pane = withId(new Pane(), "annotations");
        add(stepsStackPane, pane);

        List<Pair<Circle, Circle>> connections = new ArrayList<>();

        //Making the steps GripPane
        GridPane stepsGridPane = withId(
                new GridPane() {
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
                },
                "legs");

        add(stepsStackPane, stepsGridPane);
        add(mainVBox, stepsStackPane);

        HBox hBox = withId(new HBox(), "buttons");
        add(mainVBox, hBox);

        hBox.setAlignment(Pos.CENTER);
        scrollPane.setContent(stackPane);

        ObservableValue<Boolean> hasJourney = Bindings.createBooleanBinding(
                () -> journeyO.getValue() != null, journeyO);
        hasJourney.subscribe(b -> {
            noJourneyVBox.setVisible(b);
            stepsStackPane.setVisible(!b);
        });
        journeyO.subscribe(journey -> {
            stepsGridPane.getChildren().clear();
            hBox.getChildren().clear();
            connections.clear();

            if (journey == null) return;
            int currentRow = 0;

            for (Leg leg : journey.legs()) {
                switch (leg) {
                    case Foot foot -> {
                        Text text = new Text(FormatterFr.formatLeg(foot));
                        GridPane.setColumnIndex(text, 2);
                        GridPane.setRowIndex(text, currentRow);
                        GridPane.setColumnSpan(text, 2);
                        add(stepsGridPane, text);
                        currentRow += 1;
                    }
                    case Transport transport -> {
//                        Text depTime = withClass(new Text(FormatterFr.formatTime(transport.depTime())),
//                                "departure") ;
//                        GridPane.setConstraints(depTime, 0, currentRow);
//
//                        Circle depCircle = new Circle(CIRCLE_RADIUS);
//                        GridPane.setConstraints(depCircle, 1, currentRow);
//
//                        Stop stop = transport.depStop();
//                        Text depStation = new Text(stop.name());
//                        GridPane.setConstraints(depStation, 2, currentRow);
//
//                        Text depPlatform = withClass(new Text(FormatterFr.formatPlatformName(stop)),
//                                "departure");
//
//                        GridPane.setConstraints(depPlatform, 3, currentRow);
//                        addAll(stepsGridPane, depTime, depCircle, depStation, depPlatform);

                        //Line 1
                        Text depTime = withClass(new Text(FormatterFr.formatTime(transport.depTime())), "departure");
                        Circle depCircle = new Circle(CIRCLE_RADIUS);
                        Stop stop = transport.depStop();
                        Text depStation = new Text(stop.name());
                        Text depPlatform = withClass(new Text(FormatterFr.formatPlatformName(stop)), "departure");

                        stepsGridPane.addRow(currentRow++, depTime, depCircle, depStation, depPlatform);

                        //Line 2
                        currentRow++;
                        ImageView vehicleIcon = new ImageView(VehicleIcons.iconFor(transport.vehicle()));
                        vehicleIcon.setFitWidth(ICON_SIZE);
                        vehicleIcon.setFitHeight(ICON_SIZE);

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

                            GridPane grid = withClass(new GridPane(),"intermediate-stops");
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

                            grid.setVgap(0);  // No vertical gap between rows
                            grid.setHgap(0);  // No horizontal gap between columns

                            String stops = intStops.size() == 1 ? " arrêt, " : " arrêts, ";
                            TitledPane a = new TitledPane(intStops.size() + stops +
                                    FormatterFr.formatDuration(transport.duration()), grid);

                            currentRow++;
                            Accordion accordion = new Accordion(a);
                            GridPane.setConstraints(accordion, 2, currentRow);
                            GridPane.setColumnSpan(accordion, 2);

                            add(stepsGridPane, accordion);
                        }

                        // arrival
                        Text arrTime = new Text(FormatterFr.formatTime(transport.arrTime()));
                        Circle arrCircle = new Circle(CIRCLE_RADIUS);
                        Stop arrStop = transport.arrStop();
                        Text arrStation = new Text(arrStop.name());
                        Text arrPlatform = new Text(FormatterFr.formatPlatformName(arrStop));

                        currentRow++;
                        stepsGridPane.addRow(currentRow, arrTime, arrCircle, arrStation, arrPlatform);
                        addAll(stepsGridPane, arrTime, arrCircle, arrStation, arrPlatform);

                        connections.add(new Pair<>(depCircle, arrCircle));

                        //for next leg
                        currentRow++;
                    }
                }
            }
            //Creating the map button
            Button mapButton = new Button("Carte");
            mapButton.setOnAction(e -> {
                try {
                    Desktop.getDesktop().browse(new URI("https", "umap.osm.ch",
                            "/fr/map",
                            "data=" + JourneyGeoJsonConverter.toGeoJson(journey), null));
                }
                 catch (IOException | URISyntaxException ex) {}
            });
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
                        String icalendarContent = JourneyIcalConverter.toIcalendar(journey);
                        Files.writeString(selectedFile.toPath(), icalendarContent);
                    } catch (IOException ex) {}
                }
            });
            addAll(hBox, mapButton, calendarButton);
        });
        return new DetailUI(scrollPane);
    }

}
