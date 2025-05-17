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
import javafx.util.Subscription;

import java.util.ArrayList;
import java.util.List;


/**
 * A UI component that combines a TextField with a dynamic popup list of station suggestions.
 * As the user types, this field queries a StopIndex to display matching stop names, allowing
 * quick selection via keyboard or mouse.
 *
 * @param textfield the text field where the user enters the stop name
 * @param stopO     an observable value representing the selected or confirmed stop name
 */
public record StopField(TextField textfield, ObservableValue<String> stopO) {



    /**
     * Creates a new StopField using the given stop index to provide auto-completion suggestions.
     * A popup appears showing a list of up to 30 matching stops. The user can navigate the list
     * with the up and down arrow keys, and the final selection is stored in stopO.
     *
     * @param stopIndex the @link StopIndex used to retrieve matching stop names
     * @return a StopField with a bound popup suggestion list and observable stop value
     */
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

        List<Subscription> subscriptions = new ArrayList<>();

        textfield.focusedProperty().subscribe(f -> {
            if (f) {
                popup.show(textfield.getScene().getWindow());
                subscriptions.add(textfield.boundsInLocalProperty().subscribe(b -> {
                    popup.setAnchorX(textfield.localToScreen(b).getMinX());
                    popup.setAnchorY(textfield.localToScreen(b).getMaxY()); //because y coordinates go from up to down
                } ));

                subscriptions.add(textfield.textProperty().subscribe(t ->{
                    List<String> result = stopIndex.stopsMatching(t, 30);
                    list.getItems().setAll(result);
                    list.getSelectionModel().selectFirst();
                    if (result.isEmpty()) query.set("");
                    else {
                        list.getSelectionModel().selectedItemProperty()
                                .subscribe(query::set);
                        list.setOnMouseClicked(s -> {
                            if (list.getSelectionModel().getSelectedItem() != null) {
                                query.set(list.getSelectionModel().getSelectedItem());
                                stopO.set(list.getSelectionModel().getSelectedItem());
                                textfield.setText(list.getSelectionModel().getSelectedItem());
                                popup.hide();
                            }
                        });

                    }

                }));
            }
            else {
                subscriptions.clear();
                popup.hide();
                stopO.set(query.get());
                textfield.setText(query.get());
            }
        });

        textfield.addEventHandler(KeyEvent.KEY_PRESSED, event -> {

            if (event.getCode() == KeyCode.UP){
                int index = list.getSelectionModel().getSelectedIndex() - 1;
                if (index >= 0){
                    list.getSelectionModel().selectPrevious();
                    list.scrollTo(index);
                }
                event.consume();
            }
            else if (event.getCode() == KeyCode.DOWN){
                int index = list.getSelectionModel().getSelectedIndex() + 1;
                if (index < list.getItems().size()){
                    list.getSelectionModel().selectNext();
                    list.scrollTo(index);
                }

                event.consume();
            }

        });
        //add results of query
        popup.getContent().add(list);
        return new StopField(textfield, stopO);
}

    /**
     * Sets the stop field's text and updates the observable stop value.
     *
     * @param stop the stop name to set in the text field and observable
     */
public void setTo(String stop) {
    textfield.setText(stop);
    if (stopO instanceof SimpleObjectProperty<String> stopObs) stopObs.set(stop);
}




}
