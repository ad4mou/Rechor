package ch.epfl.rechor.gui;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.journey.Journey;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

import javax.swing.text.html.ImageView;

public class JourneyListCell extends ListCell<Journey> {


    public JourneyListCell(Journey journey){
        super();
        BorderPane pane = new BorderPane();
        pane.getStyleClass().add("journey");

        Text text = new Text(""+journey.depTime());
        add(pane, text);


        //HBox hBox = new HBox();
        //hBox.getStyleClass().add("route");
        //add(pane, hBox);

        //ImageView image = new ImageView();

        //add(hBox, text);






    }

    public void updateItem(){}




    //useful methods to clean the code

    private static <E extends Pane> void add(E parent, Node node){
        parent.getChildren().add(node);
    }

    private static <E extends Pane> void addAll(E parent, Node... nodes){
        parent.getChildren().addAll(nodes);

    }

}


