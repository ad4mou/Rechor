package ch.epfl.rechor.gui;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.journey.Journey.Leg.*;

import javafx.beans.value.ObservableValue;
import javafx.scene.Group;
import javafx.scene.Node;

import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import static ch.epfl.rechor.gui.JavaFXUtils.*;
import static ch.epfl.rechor.FormatterFr.*;

/**
 * It summarises an array of journeys. It displays the journeys in a
 * ListView using JourneyListCell
 *
 * @param rootNode         the root node of the summary UI
 * @param selectedJourneyO an observable value representing the currently selected journey
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public record SummaryUI(Node rootNode, ObservableValue<Journey> selectedJourneyO) {
    /**
     * Creates a new SummaryUI from an observable array of journeys and a current time.
     * The array view is styled with the "summary.css" stylesheet
     *
     * @param journeysO an observable value of the array of available journeys
     * @param time      an observable value representing the current time
     * @return a new SummaryUI instance with a populated and styled array view
     */
    public static SummaryUI create(ObservableValue<List<Journey>> journeysO,
                                                            ObservableValue<LocalTime> time) {
        ListView<Journey> listView = withSheets(new ListView<>(), "summary.css");
        listView.setCellFactory(j -> new JourneyListCell());

        //Updating following the journey list changes
        journeysO.subscribe((List<Journey> journeys) -> {
            listView.getItems().setAll(journeys);
            selectForTime(time.getValue(), journeys, listView);
        });
        //Updating following the time changes
        time.subscribe( t -> selectForTime(t, journeysO.getValue(), listView));
        return new SummaryUI(listView, listView.getSelectionModel().selectedItemProperty());

    }
    /**
     * A ListCell for displaying journeys objects in a list view.
     * It has departure and arrival times, vehicle type of the first leg, route, journey duration,
     * and graphically represents transfers using circles along a horizontal line placed in a way to
     * show the chronological order
     */
    private static final class JourneyListCell extends ListCell<Journey> {
        private final BorderPane borderPane = withClass(new BorderPane(), "journey");
        private final ImageView imageView = new ImageView();
        private final Text dep = withClass(new Text(), "departure");
        private final Text arr = new Text();
        private final Text direction = new Text();
        private final Text duration = new Text();
        private final List<Circle> circles = new ArrayList<>();

        /**
         * Constructs a new JourneyListCell and sets up the layout and styling.
         */
        public JourneyListCell(){
            //left
            borderPane.setLeft(dep);
            //top
            imageView.setFitHeight(20);
            imageView.setFitWidth(20);
            HBox routeHbox = withClass(new HBox(), "route");
            addAll(routeHbox, imageView, direction);
            borderPane.setTop(routeHbox);
            //Top
            HBox durationHbox = withClass(new HBox(), "duration");
            add(durationHbox, duration);
            borderPane.setBottom(durationHbox);
            //Right
            borderPane.setRight(arr);
            //Center, places all the circles and lines accordingly
            Pane pane = new Pane() {
                @Override
                protected void layoutChildren() {
                    super.layoutChildren();
                    getChildren().clear();
                    this.setPrefSize(0, 0);

                    Line line = new Line(5, getHeight() / 2,
                            getWidth() - 5, getHeight() / 2);
                    line.setStrokeWidth(2);
                    for (Circle c : circles) {
                        double factor = (double) c.getUserData();
                        c.setCenterY(line.getStartY());
                        c.setCenterX(factor * line.getEndX() + 5);
                    }

                    double lineY = line.getStartY();
                    Circle depCircle = withClass(new Circle(line.getStartX(), lineY, 3),
                                                                                "dep-arr");
                    Circle arrCircle = withClass(new Circle(line.getEndX(), lineY, 3),
                                                                            "dep-arr");
                    Group group = new Group();
                    depCircle.setUserData(0.0);
                    arrCircle.setUserData(1.0);
                    circles.add(depCircle);
                    circles.add(arrCircle);
//                    group.getChildren().addAll(circles);
//                    group.getChildren().addAll( arrCircle);
                    group.getChildren().setAll(circles);
                    addAll(this, line, group);
                }
            };
            borderPane.setCenter(pane);
        }

        /**
         * @see ListCell#updateItem(Object, boolean)
         * Updates the content of the ListCell
         *
         * @param journey the journey to display
         * @param empty   whether this cell should be empty
         */
        @Override
        public void updateItem(Journey journey, boolean empty){
            super.updateItem(journey, empty);
            if (empty || journey == null){
                setText(null);
                setGraphic(null);
            }
            else{
                //Setting all the journey details
                setGraphic(borderPane);
                dep.setText(formatTime(journey.depTime()));
                arr.setText(formatTime(journey.arrTime()));

                //Getting the first Transport Leg
                List<Leg> legs = journey.legs();
                Transport transport = legs.getFirst() instanceof Foot
                        ? (Transport) legs.get(1)
                        : (Transport) legs.getFirst();

                imageView.setImage(VehicleIcons.iconFor(transport.vehicle()));
                direction.setText(formatRouteDestination(transport));
                duration.setText(formatDuration(journey.duration()));

                //Calculates the position of the white transfer circles
                circles.clear();
                for (int i = 1; i < legs.size() - 1 ; i++) {
                    Leg leg = legs.get(i);
                    if (leg instanceof Foot){
                        Duration factor = Duration.between(journey.depTime(), leg.depTime());
                        double div = (double) factor.toMinutes()/ journey.duration().toMinutes();
                        Circle circle = withClass(new Circle(3), "transfer");
                        circle.setUserData(div);
                        circles.add(circle);
                    }
                }
            }
        }
    }

    //Scrolls to the selected time in the UI
    private static void selectForTime(LocalTime time, List<Journey> journeys,
                                      ListView<Journey> view){
        if (time != null) {
            for (int i = 0; i < journeys.size(); i++) {
                LocalDate today = journeys.getFirst().arrTime().toLocalDate();
                if (!journeys.get(i).depTime().isBefore(time.atDate(today))) {
                    view.scrollTo(i);
                    view.getSelectionModel().select(i);
                    return;
                }
            }
        }
    }
}
