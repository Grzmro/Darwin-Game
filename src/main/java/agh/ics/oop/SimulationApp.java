

package agh.ics.oop;

//import agh.ics.oop.model.*;
import agh.ics.oop.presenter.SimulationPresenter;
import agh.ics.oop.presenter.LauncherPresenter;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;

import java.util.AbstractMap;
import java.util.List;

public class SimulationApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(); // zainicjowanie wczytywania FXML
        loader.setLocation(getClass().getClassLoader().getResource("launcher.fxml"));
        Parent viewRoot = loader.load();
        configureStage(primaryStage, viewRoot);
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        System.out.println("Zamykanie aplikacji...");
        System.exit(0);
    }

    private void configureStage(Stage primaryStage, Parent viewRoot) {
        // stworzenie sceny (panelu do wyświetlania wraz zawartością z FXML)
        var scene = new Scene(viewRoot);
        // ustawienie sceny w oknie
        primaryStage.setScene(scene);

        // konfiguracja okna
        primaryStage.setTitle("Darwin World");
       // primaryStage.minWidthProperty().bind(viewRoot.minWidthProperty());
        //primaryStage.minHeightProperty().bind(viewRoot.minHeightProperty());

        //ustawianie maksymalnego rozmiaru jak rozmiar minus pasek zadań
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        primaryStage.setMaxHeight(screenBounds.getHeight());
        primaryStage.setMaxWidth(screenBounds.getWidth());
    }

}