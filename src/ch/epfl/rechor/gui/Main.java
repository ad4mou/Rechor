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

    /**
     * Launches the javafx application.
     * @param args
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Constructs a new Main instance.
     * @throws Exception if an error occurs during construction
     */
    public Main() throws Exception {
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
                    /*arr.subscribe(a -> {
                        LocalDate dateValue = date.getValue();
                        int id = stationId(stations, a);
                        if (a.isEmpty() || dateValue == null) profile = null;
                        else if (profile == null || id != profile.arrStationId()) {
                            System.out.println(id);
                            profile = router.profile(dateValue, id);
                        }
                    });
                    date.subscribe(d -> {
                        String arrStop = arr.getValue();
                        if (d == null || arrStop.isEmpty()) profile = null;
                        else if (profile == null || !d.equals(profile.date()))
                            profile = router.profile(d, stationId(stations, arrStop));
                    });*/
                    String arrStop = arr.getValue();
                    LocalDate dateValue = date.getValue();
                    System.out.println(dateValue.toString());
                    String depStop = dep.getValue();
                    int id = stationId(stations, arrStop);

                    if (arrStop.isEmpty() || depStop.isEmpty() || dateValue == null) profile = null;
                    else if (profile == null || !dateValue.equals(profile.date()) || id != profile.arrStationId()){
                        profile = router.profile(dateValue, id);
                    }

                    if (profile == null ) return new ArrayList<>();
                    else return JourneyExtractor.journeys(profile, stationId(stations, depStop));
                }, dep, arr, date
        );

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
