package ch.epfl.rechor.gui;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Popup;

import java.beans.EventHandler;


public record StopField(TextField textfield, ObservableValue<String> stopO) {

    public static StopField create(StopIndex stopIndex){


        Popup popup = new Popup();
        TextField textfield = new TextField();

//        EventHandler e = new EventHandler();
        popup.setHideOnEscape(false);

        ListView<String> list = new ListView<>();
        list.setMaxHeight(240);
        list.setFocusTraversable(false);

        //add results of query
        popup.getContent().add(list);



        return null; 
    }

    public void setTo(String stop){
        textfield.setText(stop);
        if (stopO instanceof SimpleObjectProperty<String> stopObs) stopObs.set(stop);
    }




}
