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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Popup;

import java.beans.EventHandler;
import java.security.Key;
import java.util.List;


public record StopField(TextField textfield, ObservableValue<String> stopO) {

    public static StopField create(StopIndex stopIndex) {

        SimpleObjectProperty<String> stopO = new SimpleObjectProperty<>("");


        Popup popup = new Popup();
        TextField textfield = new TextField();

        popup.setHideOnEscape(false);

        ListView<String> list = new ListView<>();
        list.setMaxHeight(240);
        list.setFocusTraversable(false);

        // do research
        SimpleObjectProperty<String> query = new SimpleObjectProperty<>("");

        textfield.disabledProperty().subscribe(d -> {
            if (d) {
                stopO.set(query.get());
                textfield.setText(query.get());
            }
            else {
                textfield.textProperty().subscribe(t ->{
                    List<String> result = stopIndex.stopsMatching(t, 30);
                    list.getItems().addAll(result);
                    if (result.isEmpty()) query.set("");
                    else {
                        String selected = list.getSelectionModel().getSelectedItem();
                        if (selected == null) query.set(result.getFirst());
                        else query.set(selected);

                    }
                });

            }
        });

        textfield.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.UP){

            }
            else if (event.getCode() == KeyCode.DOWN){
                
            }



            event.consume();
        });




        //add results of query
        popup.getContent().add(list);



        return new StopField(textfield, stopO);
}

public void setTo(String stop) {
    textfield.setText(stop);
    if (stopO instanceof SimpleObjectProperty<String> stopObs) stopObs.set(stop);
}




}
