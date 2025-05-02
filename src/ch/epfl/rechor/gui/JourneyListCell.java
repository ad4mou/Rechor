package ch.epfl.rechor.gui;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Vehicle;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Circle;

import javafx.scene.text.Text;

import javafx.scene.image.ImageView;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JourneyListCell extends ListCell<Journey> {
    private final BorderPane borderPane = new BorderPane();
    private final HBox hBox = new HBox();
    private ImageView imageView = new ImageView();
    private final Text dep = new Text();
    private final Text arr = new Text();
    private Pane pane = new Pane();
    private final Text ligne = new Text();

    private final HBox hBox2 = new HBox();
    private final Text duration = new Text();



    public JourneyListCell(){


        borderPane.getStyleClass().add("journey");
        //borderPane.setMinHeight(10);
        //borderPane.setMinWidth(10);

        //left
        dep.getStyleClass().add("departure");
        borderPane.setLeft(dep);

        //top
        hBox.getStyleClass().add("route");
        imageView.setFitHeight(20);
        imageView.setFitWidth(20);
        hBox.getChildren().addAll(imageView, ligne);
        borderPane.setTop(hBox);


        //center








         //Top

        hBox2.getStyleClass().add("duration");
        hBox2.getChildren().add(duration);
        borderPane.setBottom(hBox2);

        //Right
        borderPane.setRight(arr);


    }

    @Override
    public void updateItem(Journey journey, boolean empty){
        super.updateItem(journey, empty);
        if (empty || journey == null){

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

            List<Circle> circles = new ArrayList<>();
            List<Journey.Leg> legs = journey.legs();
            for (int i = 1; i < legs.size() - 1 ; i++) {
                Journey.Leg leg = legs.get(i);
                if (leg instanceof Journey.Leg.Foot){

                    LocalDateTime date = ((Journey.Leg.Foot) leg).depTime();

                    int position = getMinutes(date) - getMinutes(journey.depTime()) ;
                    double div = position / getMinutes(journey.duration());
                    Circle circle = new Circle(3);
                    circle.setUserData(div);
                    circles.add(circle);

            }









            }



            pane = new Pane() {

                @Override
                protected void layoutChildren(){
                    super.layoutChildren();
                    getChildren().removeIf(node -> node instanceof Line);
                    getChildren().removeIf(node -> node instanceof Circle);

                    this.setPrefSize(0,0);



                    Line line = new Line(  5, getHeight()/2 ,getWidth()-5,getHeight()/2);

                    line.setStrokeWidth(2);


                    for (Circle circle : circles ) {
                        double pos = (double) circle.getUserData();

                        circle.setCenterY(line.getStartY());
                        circle.setCenterX(pos*(this.getMaxWidth() - 10));


                    }
                    getChildren().add(line);


                }


            };

            //pane.setMaxWidth(borderPane.getWidth() - 50);
            borderPane.setCenter(pane);


            circles.forEach(c -> c.getStyleClass().add("transfer"));

            Group group = new Group();

            Circle dep = new Circle(0, pane.getHeight(), 3);
            Circle arr = new Circle(pane.getWidth() - 5, pane.getHeight(), 3);
            dep.getStyleClass().add("dep-arr");
            arr.getStyleClass().add("dep-arr");

            group.getChildren().addAll(circles);
            group.getChildren().addAll(dep, arr);
            pane.getChildren().add(group);








        }



    }




    //useful methods to clean the code

    private static <E extends Pane> void add(E parent, Node node){
        parent.getChildren().add(node);
    }

    private static <E extends Pane> void addAll(E parent, Node... nodes){
        parent.getChildren().addAll(nodes);

    }
    private static int getMinutes(LocalDateTime date ){
        return date.getHour() * 60 + date.getMinute();

    }

    private static int getMinutes(Duration duration){
        return (int)(duration.toMinutes());
    }

}


