package ch.epfl.rechor.gui;




import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Group;
import javafx.scene.Node;

import javafx.scene.control.Cell;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.util.Pair;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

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

        journeysO.subscribe((List<Journey> journeys) -> {
            view.getItems().setAll(journeys);
        });

        time.subscribe( t -> {
            if (!(t == null)){
                List<Journey> journeys = journeysO.getValue();
                for (int i = 0; i < journeys.size(); i++) {
                    if ( getMinutes(journeys.get(i).depTime().toLocalTime())  >= getMinutes(t)) {
                        view.scrollTo(i);
                        view.getSelectionModel().select(i);
                        break;
                    }
                }
            }
        });

        return new SummaryUI(view, view.getSelectionModel().selectedItemProperty());

    }
    /**
     * A ListCell for displaying journeys objects in a list view.
     * It has departure and arrival times, vehicle type of the first leg, route, journey duration,
     * and graphically represents transfers using circles along a horizontal line placed in a way to
     * show the chronological order
     */
    private static final class JourneyListCell extends ListCell<Journey> {
        private final BorderPane borderPane = new BorderPane();
        private final HBox hBox = new HBox();
        private final ImageView imageView = new ImageView();
        private final Text dep = new Text();
        private final Text arr = new Text();
        private final Pane pane;
        private final Text ligne = new Text();
        private final HBox hBox2 = new HBox();
        private final Text duration = new Text();
        private final List<Circle> circles = new ArrayList<>();

        /**
         * Constructs a new JourneyListCell and sets up the layout and styling.
         */
        public JourneyListCell(){


            borderPane.getStyleClass().add("journey");

            //left
            dep.getStyleClass().add("departure");
            borderPane.setLeft(dep);

            //top
            hBox.getStyleClass().add("route");
            imageView.setFitHeight(20);
            imageView.setFitWidth(20);
            hBox.getChildren().addAll(imageView, ligne);
            borderPane.setTop(hBox);

            //Top
            hBox2.getStyleClass().add("duration");
            hBox2.getChildren().add(duration);
            borderPane.setBottom(hBox2);

            //Right
            borderPane.setRight(arr);

            //Center
            pane = new Pane() {
                @Override
                protected void layoutChildren(){
                    super.layoutChildren();
                    getChildren().clear();
                    this.setPrefSize(0,0);

                    Line line = new Line(  5, getHeight()/2 ,getWidth()-5,getHeight()/2);
                    line.setStrokeWidth(2);
                    getChildren().add(line);

                    for (Circle c : circles) {
                        double factor = (double) c.getUserData();
                        c.setCenterY(line.getStartY());
                        c.setCenterX(factor * line.getEndX() + 5);
                        c.getStyleClass().add("transfer");
                    }

                    double lineY = line.getStartY();
                    Circle depCircle = new Circle(line.getStartX(), lineY, 3);
                    Circle arrCircle = new Circle(line.getEndX(), lineY , 3);
                    depCircle.getStyleClass().add("dep-arr");
                    arrCircle.getStyleClass().add("dep-arr");

                    Group group = new Group();
                    group.getChildren().addAll(circles);
                    group.getChildren().addAll(depCircle, arrCircle);
                    getChildren().add(group);
                }
            };
            borderPane.setCenter(pane);


        }

        /**
         * Updates the content of this ListCell.
         *
         * @param journey the journey to display
         * @param empty   whether this cell should be empty
         */
        @Override
        public void updateItem(Journey journey, boolean empty){
            super.updateItem(journey, empty);
            if (empty || journey == null){
                setGraphic(null);
            }


            else{
                setGraphic(borderPane);
                arr.setText(FormatterFr.formatTime(journey.arrTime()));

                //Getting the first Transport Leg
                Journey.Leg.Transport transport;
                switch (journey.legs().getFirst()){
                    case Journey.Leg.Foot f -> {
                        transport = (Journey.Leg.Transport) journey.legs().get(1);
                        dep.setText(FormatterFr.formatTime(transport.depTime()));
                    }
                    case Journey.Leg.Transport t ->{
                        transport = t;
                        dep.setText(FormatterFr.formatTime(journey.depTime()));
                    }
                }

                imageView.setImage(VehicleIcons.iconFor(transport.vehicle()));
                ligne.setText(FormatterFr.formatRouteDestination(transport));
                duration.setText("" + FormatterFr.formatDuration(journey.duration()));

                List<Journey.Leg> legs = journey.legs();
                circles.clear();
                for (int i = 1; i < legs.size() - 1 ; i++) {
                    Journey.Leg leg = legs.get(i);
                    if (leg instanceof Journey.Leg.Foot){
                        double position = getMinutes(leg.depTime()) - getMinutes(journey.depTime()) ;
                        double div = position / getMinutes(journey.duration());
                        Circle circle = new Circle(3);
                        circle.setUserData(div);
                        circles.add(circle);
                    }
                }
            }
        }

    }
    //useful methods to clean the code
    private static <E extends Pane> void add(E parent, Node node){
        parent.getChildren().add(node);
    }

    private static <E extends Pane> void addAll(E parent, Node... nodes){
        parent.getChildren().addAll(nodes);

    }
    private static double getMinutes(LocalDateTime date ){
        return date.getHour() * 60 + date.getMinute();

    }

    private static double getMinutes(Duration duration){
        return (double) (duration.toMinutes());
    }


    private static double getMinutes(LocalTime date ){
        return date.getHour() * 60 + date.getMinute();

    }

}
