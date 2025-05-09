package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import ch.epfl.rechor.journey.Stop;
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
import java.util.List;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * represents the part of the graphic interface that shows the details of the journey
 *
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
        Pane stepsPane = new Pane();
        stepsPane.setId("annotations");
        add(stepsStackPane, stepsPane);

        GridPaneUpdate lines = new GridPaneUpdate();
        add(stepsPane, lines);
        lines.setMouseTransparent(true);


        GridPaneUpdate stepsGridPane = new GridPaneUpdate();
        stepsGridPane.setId("legs");

        addAll(stepsPane, stepsGridPane);
        add(mainVBox, stepsStackPane);

        HBox hBox = new HBox();
        hBox.setId("buttons");
        add(mainVBox, hBox);

        mainVBox.setAlignment(Pos.CENTER);
        hBox.setAlignment(Pos.CENTER);

        stepsPane.setMinHeight(Region.USE_PREF_SIZE);


        journeyO.subscribe(journey -> {
            stepsGridPane.getChildren().clear();
            hBox.getChildren().clear();

            boolean hasJourney = (journey != null);

            //creation des legs
            if (hasJourney) {
                System.out.println(journey.legs().size());
                int currentRow = 0;
                int i = 0;
                for (Journey.Leg leg : journey.legs()) {
                    i++;
                    System.out.println(i);
                    switch (leg) {
                        case Journey.Leg.Foot foot -> {
                            foot(foot, currentRow, stepsGridPane);
                            currentRow += 1;
                        }

                        case Journey.Leg.Transport transport -> {

                            //Line 1
                            Text depTime = new Text(FormatterFr.formatTime(transport.depTime()));
                            depTime.getStyleClass().add("departure");
                            GridPaneUpdate.setConstraints(depTime, 0, currentRow);

                            Circle depCircle = new Circle(3);
                            GridPaneUpdate.setConstraints(depCircle, 1, currentRow);

                            Stop stop = transport.depStop();
                            Text depStation = new Text(stop.name());
                            GridPaneUpdate.setConstraints(depStation, 2, currentRow);

                            String platform = stop.platformName();
                            Text depPlatform;
                            if (platform.isEmpty()) depPlatform = new Text(platform);
                            else {
                                depPlatform = new Text("voie " + platform);
                            }
                            depPlatform.getStyleClass().add("departure");

                            GridPaneUpdate.setConstraints(depPlatform, 3, currentRow);
                            addAll(stepsGridPane, depTime, depCircle, depStation, depPlatform);

                            //Line 2
                            ImageView vehicleIcon = new ImageView(VehicleIcons.iconFor(transport.vehicle()));
                            vehicleIcon.setFitWidth(31);
                            vehicleIcon.setFitHeight(31);

                            Text destination = new Text(FormatterFr.formatRouteDestination(transport));

                            GridPaneUpdate.setConstraints(vehicleIcon, 0, currentRow + 1);
                            GridPaneUpdate.setRowSpan(vehicleIcon, 2);
                            GridPaneUpdate.setConstraints(destination, 2, currentRow + 1);
                            GridPaneUpdate.setColumnSpan(destination, 2);

                            GridPaneUpdate.setValignment(vehicleIcon, VPos.CENTER);


                            addAll(stepsGridPane, vehicleIcon, destination);

                            int lineCount = 3;

                            //  intermediate stops
                            List<Journey.Leg.IntermediateStop> intStops = transport.intermediateStops();
                            if (!intStops.isEmpty()) {
                                GridPaneUpdate grid = intStops(intStops);
                                TitledPane a;
                                if (intStops.size() == 1) a = new TitledPane(
                                        intStops.size() + " arrêt, " + FormatterFr
                                                .formatDuration(transport.duration()), grid);
                                else a = new TitledPane(
                                        intStops.size() + " arrêts, " + FormatterFr
                                                .formatDuration(transport.duration()), grid);
                                Accordion accordion = new Accordion(a);
                                GridPaneUpdate.setConstraints(accordion, 2, currentRow + 2);
                                GridPaneUpdate.setColumnSpan(accordion, 2);

                                add(stepsGridPane, accordion);
                                GridPaneUpdate.setConstraints(grid, 2, currentRow + 2);
                                GridPaneUpdate.setColumnSpan(grid, 2);
                                grid.getStyleClass().add("intermediate-stops");
                                add(stepsGridPane, grid);

                                lineCount = 4;
                                grid.setVgap(0);  // No vertical gap between rows
                                grid.setHgap(0);  // No horizontal gap between columns

                            }

                            // arrival
                            Text arrTime = new Text(FormatterFr.formatTime(transport.arrTime()));
                            Circle arrCircle = new Circle(3);
                            Stop arrStop = transport.arrStop();
                            Text arrStation = new Text(arrStop.name());
                            Text arrPlatform;
                            String ap = arrStop.platformName();
                            if (ap.isEmpty()) arrPlatform = new Text(ap);
                            else arrPlatform = new Text("voie " + ap);


                            GridPaneUpdate.setConstraints(arrTime, 0, currentRow + lineCount - 1);
                            GridPaneUpdate.setConstraints(arrCircle, 1, currentRow + lineCount - 1);
                            GridPaneUpdate.setConstraints(arrStation, 2, currentRow + lineCount - 1);
                            GridPaneUpdate.setConstraints(arrPlatform, 3, currentRow + lineCount - 1);

//                            System.out.println(currentRow);
                            addAll(stepsGridPane, arrTime, arrCircle, arrStation, arrPlatform);

                            currentRow += lineCount;

                            lines.addConnection(depCircle, arrCircle);
                        }
                    }
                    System.out.println(i);
                }

                add(hBox, mapButton(journey));
                add(hBox, calendarButton(journey));
            }

            // setting the visibility of the "Aucun Voyage" text
            noJourneyVBox.setVisible(!hasJourney);
            stepsStackPane.setVisible(hasJourney);
        });

        scrollPane.setContent(stackPane);

        return new DetailUI(scrollPane);
    }

    /**
     * @param journey the journey to represent
     * @return the button that leads to a map representation of the Journey
     */
    private static Button mapButton(Journey journey) {
        Button mapButton = new Button("Carte");

        mapButton.setOnAction(e -> {
            try {
                String scheme = "https";
                String authority = "umap.osm.ch";
                String path = "/fr/map";
                String request = "data=" + JourneyGeoJsonConverter.toGeoJson(journey);
                Desktop.getDesktop().browse(new URI(scheme, authority, path, request, null));

            } catch (URISyntaxException ex) {
                System.out.println("URISyntaxException");
            } catch (IOException ex) {
                System.out.println("IOException");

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
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("iCalendar", "*.ics"));
            String defaultFileName = "voyage_" + journey.legs().getFirst().depTime().toLocalDate() + ".ics";
            fileChooser.setInitialFileName(defaultFileName);

            File selectedFile = fileChooser.showSaveDialog(null);
            if (selectedFile != null) {
                try {
                    String icalContent = JourneyIcalConverter.toIcalendar(journey);
                    Files.writeString(selectedFile.toPath(), icalContent);

                } catch (IOException j) {
                    System.out.println("IOException");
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
        GridPaneUpdate.setColumnIndex(text, 2);
        GridPaneUpdate.setRowIndex(text, row);
        GridPaneUpdate.setColumnSpan(text, 2);
        add(grid, text);
    }

    private static GridPaneUpdate intStops(List<Journey.Leg.IntermediateStop> intStops) {
        GridPaneUpdate grid = new GridPaneUpdate();
        for (int i = 0; i < intStops.size(); i++) {


            Journey.Leg.IntermediateStop intStop = intStops.get(i);
            Text arrivalTime = new Text(FormatterFr.formatTime(intStop.arrTime()));
            Text departureTime = new Text(FormatterFr.formatTime(intStop.depTime()));
            Text stationName = new Text(intStop.stop().name());

            GridPaneUpdate.setConstraints(arrivalTime, 0, i);
            GridPaneUpdate.setConstraints(departureTime, 1, i);
            GridPaneUpdate.setConstraints(stationName, 2, i);

            addAll(grid, arrivalTime, departureTime, stationName);

        }
        return grid;
    }
}
