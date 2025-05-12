package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import javafx.util.converter.LocalTimeStringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoField;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * A record representing the user interface component for querying journeys.
 * This UI allows users to input departure and arrival stops, select a date,
 * and enter a time.
 *
 * @param rootNode the root Node of the query UI
 * @param depStopO the observable value for the departure stop
 * @param arrStopO the observable value for the arrival stop
 * @param dateO    the observable value for the selected date
 * @param timeO    the observable value for the selected time
 */
public record QueryUI(Node rootNode, ObservableValue<String> depStopO,
                      ObservableValue<String> arrStopO, ObservableValue<LocalDate> dateO,
                      ObservableValue<LocalTime> timeO) {

/**
 * Creates a new QueryUI based on the given stop index.
 * This method sets up the graphical components including stop fields, date picker,
 * and time input, and arranges them in a vertical layout. It also defines the behavior
 * of the swap button used to exchange departure and arrival stops.
 *
 * @param stopIndex the StopIndex used to validate and complete stop names
 * @return a new QueryUI instance containing the constructed UI and observable values
 */
    public static QueryUI create(StopIndex stopIndex){
        VBox vBox = new VBox();
        vBox.getStylesheets().add("query.css");

        HBox hBox1 = new HBox();
        HBox hBox2 = new HBox();
        addAll(vBox, hBox1, hBox2);

        Label dep = new Label("Départ\u202f:");
        StopField depStop = StopField.create(stopIndex);
        depStop.textfield().setId("depStop");
        depStop.textfield().setPromptText("Nom de l'arrêt de départ");



        Label arr = new Label("Arrivée\u202f:");
        StopField arrStop = StopField.create(stopIndex);
        arrStop.textfield().setPromptText("Nom de l'arrêt d'arrivée");

        Button swap = new Button("↔");
        swap.setOnAction(e -> {
            String s1 = depStop.textfield().getText();
            String s2 = arrStop.textfield().getText();
            depStop.textfield().setText(s2);
            arrStop.textfield().setText(s1);
        });

        addAll(hBox1, dep, depStop.textfield(), swap, arr, arrStop.textfield());

        Label date = new Label("Date\u202f:");
        DatePicker datePicker = new DatePicker();
        datePicker.setId("date");

        Label hour = new Label("Heure\u202f:");
        TextField time = new TextField();

        DateTimeFormatter hourToStr = new DateTimeFormatterBuilder()
                .appendValue(ChronoField.HOUR_OF_DAY, 2)
                .appendLiteral(":")
                .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
                .toFormatter();

        DateTimeFormatter strToDate = DateTimeFormatter.ofPattern("H:mm");

        LocalTimeStringConverter sc = new LocalTimeStringConverter(hourToStr, strToDate);
        TextFormatter<LocalTime> timeFormatter = new TextFormatter<>(sc);
        time.setTextFormatter(timeFormatter);
        time.setId("time");


        addAll(hBox2, date, datePicker, hour, time);



        return new QueryUI(vBox, depStop.stopO(), arrStop.stopO(),  datePicker.valueProperty(), timeFormatter.valueProperty());
    }

    //useful methods to clean the cod
    private static <E extends Pane> void addAll(E parent, Node... nodes) {
        parent.getChildren().addAll(nodes);

    }

    private static <E extends Pane> void add(E parent, Node node) {
        parent.getChildren().add(node);
    }

}
