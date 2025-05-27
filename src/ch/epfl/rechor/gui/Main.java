package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.*;
import ch.epfl.rechor.timetable.*;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

/**
 * This class launches the ReCHor application
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class Main extends Application {
    public static final String TIMETABLE_FILENAME = "timetable-19";
    private Profile profile;

    /**
     * Launches the javafx application.
     * @param args launches the application
     */
    public static void main(String[] args) {
        launch(args);
    }


    /**
     * Starts the JavaFX application by setting up the user interface and data.
     * This method initialises the timetable, router, and UI components. These results are then
     * displayed in summary and detail views.
     *
     * @param primaryStage the main window of the application
     * @throws Exception if an error occurs during initialisation
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        TimeTable timetable = FileTimeTable.in(Path.of(TIMETABLE_FILENAME));
        Router router = new Router(timetable);

        Stations stations = timetable.stations();
        List<String> stationNames = new ArrayList<>();
        StationAliases aliases = timetable.stationAliases();
        Map<String, String> map = new TreeMap<>();

        //Making the list of stationNames and the aliases map for the StopIndex
        for (int i = 0; i < stations.size(); i++) {
            stationNames.add(stations.name(i));
        }
        for (int i = 0; i < aliases.size(); i++) {
            map.put(aliases.alias(i), aliases.stationName(i));
        }
        StopIndex stopIndex = new StopIndex(stationNames, map);
        BorderPane borderPane = new BorderPane();
        QueryUI query = QueryUI.create(stopIndex);
        borderPane.setTop(query.rootNode());

        SplitPane splitPane = new SplitPane();

        ObservableValue<String> dep = query.depStopO();
        ObservableValue<String> arr = query.arrStopO();
        ObservableValue<LocalDate> date = query.dateO();

        //Creating the list of journeys, it depends on the departure, the arrival and the date
        ObservableValue<List<Journey>> journeysO = Bindings.createObjectBinding(
                () -> {
                    LocalDate dateValue = date.getValue();
                    int arrId = stationNames.indexOf(arr.getValue());
                    int depId = stationNames.indexOf(dep.getValue());
                    if (arrId == -1 || dateValue == null) profile = null;
                    else if (profile == null || !dateValue.equals(profile.date())
                            || arrId != profile.arrStationId())
                        profile = router.profile(dateValue, arrId);
                    if (profile == null || depId == -1) return List.of();
                    else return JourneyExtractor.journeys(profile, depId);
                }, dep, arr, date
        );

        SummaryUI summary = SummaryUI.create(journeysO, query.timeO());
        DetailUI detail = DetailUI.create(summary.selectedJourneyO());
        splitPane.getItems().addAll(summary.rootNode(), detail.rootNode());
        borderPane.setCenter(splitPane);

        Scene scene = new Scene(borderPane);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.setTitle("ReCHor");
        primaryStage.show();

        Platform.runLater(() ->
                scene.lookup("#depStop").requestFocus());
    }
}
