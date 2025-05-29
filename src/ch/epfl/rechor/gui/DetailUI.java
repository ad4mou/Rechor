package ch.epfl.rechor.gui;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.journey.Journey.Leg.*;
import ch.epfl.rechor.journey.Stop;

import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Bounds;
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

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ch.epfl.rechor.gui.JavaFXUtils.*;
import static ch.epfl.rechor.FormatterFr.*;
import static ch.epfl.rechor.journey.JourneyGeoJsonConverter.*;
import static ch.epfl.rechor.journey.JourneyIcalConverter.*;

/**
 * represents the part of the graphic interface that shows the details of the journey
 *
 * @param rootNode the node at the root of DetailUI's the scene graph
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public record DetailUI(Node rootNode) {
    private static final double ICON_SIZE = 31;
    private static final double CIRCLE_RADIUS = 3;
    private static final FileChooser fileChooser = createFileChooser();

    /**
     * creates the DetailUI Interface of the given observable journey
     *
     * @param journeyO the journey to show
     * @return a scene graph of DetailUI showing the given journey
     */
    public static DetailUI create(ObservableValue<Journey> journeyO) {

        //Creation of the JavaFX layout
        ScrollPane scrollPane = withSheetsAndId(new ScrollPane(),
                                        "detail.css", "detail");
        StackPane stackPane = new StackPane();
        scrollPane.setContent(stackPane);
        VBox mainVBox = new VBox();
        add(stackPane, mainVBox);

        // The text for when there is no journey
        VBox noJourneyVBox = withId(new VBox(), "no-journey");
        Text noJourneyText = new Text("Aucun voyage");

        add(noJourneyVBox, noJourneyText);
        add(stackPane, noJourneyVBox);

        // StackPane for annotations and legs
        StackPane stepsStackPane = new StackPane();
        Pane pane = withId(new Pane(), "annotations");

        //this map stores the circles to create red lines linking them
        Map<Circle, Circle> connections = new HashMap<>();
        //Making the steps GripPane to represent the legs of the journey
        GridPane stepsGridPane = withId(
                new GridPane() {
                    @Override
                    protected void layoutChildren() {
                        super.layoutChildren();
                        pane.getChildren().clear();
                        connections.forEach((depCircle, arrCircle) -> {
                            Bounds startBound = depCircle.getBoundsInParent();
                            Bounds endBound = arrCircle.getBoundsInParent();
                            Line line = new Line(startBound.getCenterX(), startBound.getCenterY(),
                                                    endBound.getCenterX(), endBound.getCenterY());
                            line.setStroke(Color.RED);
                            line.setStrokeWidth(2);
                            pane.getChildren().add(line);
                        });
                    }
                }, "legs");

        addAll(stepsStackPane, pane, stepsGridPane);

        HBox hBox = withId(new HBox(), "buttons");
        addAll(mainVBox, stepsStackPane, hBox);


        scrollPane.setContent(stackPane);

        //Setting the visibility of the "Aucun Voyage" Text and the journey details pane
        ObservableBooleanValue hasJourney = Bindings.createBooleanBinding(
                                    () -> journeyO.getValue() != null, journeyO);
        noJourneyVBox.visibleProperty().bind(Bindings.not(hasJourney));
        mainVBox.visibleProperty().bind(hasJourney);

        //Updating the view following the journey changes
        journeyO.subscribe(journey -> {
            stepsGridPane.getChildren().clear();
            hBox.getChildren().clear();
            connections.clear();
            if (journey == null) return;
            int currentRow = 0;
            for (Leg leg : journey.legs()) {
                switch (leg) {
                    case Foot foot -> stepsGridPane.add(new Text(formatLeg(foot)), 2,
                                                                currentRow++, 2, 1);
                    case Transport transport -> {
                        //Line 1 showing the departure
                        Text depTime = withClass(new Text( formatTime(transport.depTime())),
                                                                            "departure");
                        Circle depCircle = new Circle(CIRCLE_RADIUS);
                        Stop stop = transport.depStop();
                        Text depStation = new Text(stop.name());
                        Text depPlatform = withClass(new Text(formatPlatformName(stop)),
                                                                        "departure");
                        stepsGridPane.addRow(currentRow++, depTime, depCircle, depStation,
                                                                                    depPlatform);

                        //Line 2 showing the vehicle and destination
                        ImageView vehicleIcon = new ImageView(VehicleIcons
                                                                    .iconFor(transport.vehicle()));
                        vehicleIcon.setFitWidth(ICON_SIZE);
                        vehicleIcon.setFitHeight(ICON_SIZE);

                        Text destination = new Text(formatRouteDestination(transport));
                        stepsGridPane.add(vehicleIcon, 0, currentRow);
                        stepsGridPane.add(destination, 2, currentRow++, 2, 1);

                        // Line 3 showing the intermediate stops accordion (if there are any)
                        List<IntermediateStop> intStops = transport.intermediateStops();
                        if (!intStops.isEmpty()) {
                            GridPane.setRowSpan(vehicleIcon, 2);
                            GridPane grid = withClass(new GridPane(), "intermediate-stops");
                            for (int i = 0; i < intStops.size(); i++) {
                                IntermediateStop intStop = intStops.get(i);
                                Text arrivalTime = new Text(formatTime(intStop.arrTime()));
                                Text departureTime = new Text(formatTime(intStop.depTime()));
                                Text stationName = new Text(intStop.stop().name());
                                grid.addRow(i, arrivalTime, departureTime, stationName);
                            }

                            String stops = intStops.size() == 1 ? " arrêt, " : " arrêts, ";
                            TitledPane titledPane = new TitledPane(intStops.size() + stops +
                                                    formatDuration(transport.duration()), grid);
                            Accordion accordion = new Accordion(titledPane);
                            stepsGridPane.add(accordion, 2, currentRow++, 2, 1);
                        }
                        // Line 4 showing the arrival
                        Text arrTime = new Text(formatTime(transport.arrTime()));
                        Circle arrCircle = new Circle(CIRCLE_RADIUS);
                        Stop arrStop = transport.arrStop();
                        Text arrStation = new Text(arrStop.name());
                        Text arrPlatform = new Text(formatPlatformName(arrStop));
                        stepsGridPane.addRow(currentRow++, arrTime, arrCircle, arrStation,
                                                                                    arrPlatform);
                        connections.put(depCircle, arrCircle);
                    }
                }
            }
            addAll(hBox, mapButton(journey), calendarButton(journey));
        });
        return new DetailUI(scrollPane);
    }

    //Makes the button to save the journey to iCalendar format
    private static Button calendarButton(Journey journey) {
        Button calendarButton = new Button("Calendrier");
        calendarButton.setOnAction(e -> {
            fileChooser.setInitialFileName("voyage_"+ journey.depTime().toLocalDate() +".ics");
            File selectedFile = fileChooser.showSaveDialog(null);
            if (selectedFile != null) try {
                Files.writeString(selectedFile.toPath(), toIcalendar(journey));
            } catch (IOException exception){
                throw new UncheckedIOException(exception);
            }
        });
        return calendarButton;
    }
    //Makes the button showing the journey on a map
    private static Button mapButton(Journey journey) {
        Button mapButton = new Button("Carte");
        mapButton.setOnAction(e -> {
            try {
                Desktop.getDesktop().browse(new URI("https", "umap.osm.ch", "/fr/map",
                                                        "data=" + toGeoJson(journey), null));
            }
             catch (IOException exception) {
                throw new UncheckedIOException(exception);
             }
            catch (URISyntaxException exception){
                throw new RuntimeException();
            }
        });
        return mapButton;
    }
    //Creates the FileChooser to avoid creating it every time
    private static FileChooser createFileChooser(){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("iCalendar");
        fileChooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("iCalendar", "*.ics"));
        return fileChooser;
    }
}
