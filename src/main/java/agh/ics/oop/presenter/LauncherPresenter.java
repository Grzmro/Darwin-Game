package agh.ics.oop.presenter;

import agh.ics.oop.Simulation;
import agh.ics.oop.model.config.SeasonManagerConfig;
import agh.ics.oop.model.config.SimulationConfig;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;

public class LauncherPresenter {
    @FXML
    TextField widthField;
    @FXML
    TextField heightField;
    @FXML
    TextField initialAnimalsField;
    @FXML
    TextField plantEnergyField;
    @FXML
    TextField startEnergyField;
    @FXML
    TextField dailyEnergyCostField;
    @FXML
    TextField minMutationsField;
    @FXML
    TextField maxMutationsField;
    @FXML
    TextField genomeLengthField;
    @FXML
    TextField plantGrowthField;
    @FXML
    TextField initialPlantsField;

    @FXML
    public void onStartClicked() {
        try {
            int width = Integer.parseInt(widthField.getText());
            int height = Integer.parseInt(heightField.getText());
            int initialAnimals = Integer.parseInt(initialAnimalsField.getText());
            int initialPlants = Integer.parseInt(initialPlantsField.getText());
            int plantEnergy = Integer.parseInt(plantEnergyField.getText());
            int startEnergy = Integer.parseInt(startEnergyField.getText());
            int dailyCost = Integer.parseInt(dailyEnergyCostField.getText());
            int plantGrowth = Integer.parseInt(plantGrowthField.getText());
            int minMutations = Integer.parseInt(minMutationsField.getText());
            int maxMutations = Integer.parseInt(maxMutationsField.getText());
            int genomeLength = Integer.parseInt(genomeLengthField.getText());

            if (width <= 0 || height <= 0) {
                showError("Width and Height must be positive numbers.");
                return;
            }
            if (initialAnimals < 0 || initialPlants < 0) {
                showError("Number of animals and plants cannot be negative.");
                return;
            }
            if (plantEnergy <= 0 || startEnergy <= 0) {
                showError("Energy values must be positive.");
                return;
            }
            if (dailyCost < 0 || plantGrowth < 0) {
                showError("Daily cost and plant growth cannot be negative.");
                return;
            }
            if (minMutations < 0 || maxMutations < minMutations) {
                showError("Mutations: min must be non-negative and max must be >= min.");
                return;
            }
            if (genomeLength <= 0) {
                showError("Genome length must be positive.");
                return;
            }

            SeasonManagerConfig seasonsConfig = new SeasonManagerConfig(10, -5, 2, 35, 20, 5, 20, 20, 5, 5);
            SimulationConfig config = new SimulationConfig(
                    width, height,
                    initialPlants,
                    plantEnergy,
                    plantGrowth,
                    initialAnimals,
                    startEnergy,
                    dailyCost,
                    startEnergy / 2,
                    startEnergy / 4,
                    minMutations,
                    maxMutations,
                    genomeLength,
                    seasonsConfig);

            startSimulationWindow(config);
        } catch (NumberFormatException e) {
            showError("Invalid number format. Please enter valid integers.");
        } catch (IOException e) {
            showError("Error loading simulation interface: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void startSimulationWindow(SimulationConfig config) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane viewRoot = loader.load();

        SimulationPresenter presenter = loader.getController();

        javafx.scene.canvas.Canvas canvas = new javafx.scene.canvas.Canvas(400, 400);
        javafx.scene.layout.VBox centerBox = new javafx.scene.layout.VBox(canvas);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setStyle("-fx-padding: 10; -fx-background-color: #333333;");

        viewRoot.setCenter(centerBox);

        presenter.setValues(canvas);

        Simulation simulation = new Simulation(config);
        presenter.setSimulation(simulation);

        Stage stage = new Stage();
        Scene scene = new Scene(viewRoot);
        stage.setScene(scene);
        stage.setTitle("Simulation Window");

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        stage.setMaxHeight(screenBounds.getHeight());
        stage.setMaxWidth(screenBounds.getWidth());
        stage.show();

        stage.setOnCloseRequest(e -> simulation.pause());

        Thread simulationThread = new Thread(simulation);
        simulationThread.start();
    }

    private void showError(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Configuration Error");
        alert.setHeaderText("Invalid Configuration");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
