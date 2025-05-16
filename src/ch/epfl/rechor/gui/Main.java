package ch.epfl.rechor.gui;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.*;
import ch.epfl.rechor.timetable.*;
import ch.epfl.rechor.timetable.mapped.BufferedStationAliases;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Binding;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.IntStream;

public final class Main extends Application {
    private ObservableValue<List<Journey>> journeysO;
    private Profile profile;
    private LocalDate cachedDate = LocalDate.now();
    private int cachedArrId = -1;

    /**
     * Launches the javafx application.
     * @param args
     */
    public static void main(String[] args) {
        launch(args);
    }


    /**
     * Starts the JavaFX application by setting up the user interface and data.
     * This method initializes the timetable, router, and UI components. These results are then
     * displayed in summary and detail views.
     *
     * @param primaryStage the main window of the application
     * @throws Exception if an error occurs during initialization
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        TimeTable TT = new CachedTimeTable(FileTimeTable.in(Path.of("timetable"))); //nom à changer
        Router router = new Router(TT);

        //Creation des listes de stations
        Stations stations = TT.stations();
        List<String> stationNames = new ArrayList<>();
        StationAliases aliases = TT.stationAliases();
        Map<String, String> map = new HashMap<>();

        for (int i = 0; i < stations.size(); i++) {
            stationNames.add(stations.name(i));
        }
        Collections.sort(stationNames);

        IntStream.range(0, aliases.size()).forEach(i -> map.put(aliases.alias(i), aliases.stationName(i)));
        StopIndex stopIndex = new StopIndex(stationNames, map);

        BorderPane borderPane = new BorderPane();
        QueryUI query = QueryUI.create(stopIndex);
        borderPane.setTop(query.rootNode());

        SplitPane splitPane = new SplitPane();
        borderPane.setCenter(splitPane);

        ObservableValue<String> dep = query.depStopO();
        ObservableValue<String> arr = query.arrStopO();
        ObservableValue<LocalDate> date = query.dateO();


        journeysO = Bindings.createObjectBinding(
                () -> {
                    LocalDate dateValue = date.getValue();
                    int arrId = stationId(stations, arr.getValue());
                    int depId = stationId(stations, dep.getValue());

                    if (arrId == -1 || dateValue == null) profile = null;
                    else if (profile == null || !dateValue.equals(profile.date()) || arrId != profile.arrStationId()) {

                        profile = router.profile(dateValue, arrId);
                    }

                    if (profile == null || depId == -1) return List.of();
                    else {
                        return JourneyExtractor.journeys(profile, depId);
                    }
                }, dep, arr, date
        );

        /*ObservableValue<List<Journey>> journeysO = Bindings.createObjectBinding(
                () -> {
                    arr.subscribe(a -> {
                        if (a.isEmpty() || date.getValue() == null) profile = null;
                        else profile = router.profile(date.getValue(), stationId(stations, a));
                    });
                    date.subscribe(d -> {
                        if (d == null || arr.getValue().isEmpty()) profile = null;
                        else profile = router.profile(d, stationId(stations, arr.getValue()));
                    });
                    if (profile == null ) return new ArrayList<>();
                    else return JourneyExtractor.journeys(profile, stationId(stations, dep.getValue()));
                }, dep, arr, date
        );*/



        SummaryUI summary = SummaryUI.create(journeysO, query.timeO());
        DetailUI detail = DetailUI.create(summary.selectedJourneyO());
        splitPane.getItems().addAll(summary.rootNode(), detail.rootNode());


        Scene scene = new Scene(borderPane);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.setTitle("ReCHor");
        primaryStage.show();

        Platform.runLater(() ->
                scene.lookup("#depStop").requestFocus());


    }

    static int stationId(Stations stations, String stationName) {
        for (int i = 0; i < stations.size(); i++) {
            if (stations.name(i).equals(stationName)) return i;
        }
        return -1;
    }
}
