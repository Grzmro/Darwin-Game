package agh.ics.oop.presenter;

import agh.ics.oop.Simulation;
import agh.ics.oop.model.*;
import agh.ics.oop.model.util.*;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;

public class SimulationPresenter implements MapChangeListener {
    private DarwinMap worldMap;
    private SimulationStatistics statistics;
    private SeasonManager seasonManager;
    private Simulation simulation;

    @FXML
    private Label infoLabel;
    @FXML
    private Label seasonLabel;
    @FXML
    private Label temperatureLabel;
    @FXML
    private Label animalCountLabel;
    @FXML
    private Label plantCountLabel;
    @FXML
    private Label freeFieldsLabel;
    @FXML
    private Label avgEnergyLabel;
    @FXML
    private Label avgLifespanLabel;
    @FXML
    private Label avgChildrenLabel;
    @FXML
    private Label dayLabel;
    @FXML
    private javafx.scene.control.Button pauseButton;
    @FXML
    private javafx.scene.control.CheckBox highlightGenotypeCheckBox;

    @FXML
    private Label trackedEnergyLabel;
    @FXML
    private Label trackedGenomeLabel;
    @FXML
    private Label trackedActiveGeneLabel;
    @FXML
    private Label trackedPlantsLabel;
    @FXML
    private Label trackedChildrenLabel;
    @FXML
    private Label trackedDescendantsLabel;
    @FXML
    private Label trackedAgeLabel;
    @FXML
    private Label trackedDeathLabel;

    private Canvas mapCanvas;
    private boolean isPaused = false;
    private boolean highlightDominantGenotype = false;
    private Animal trackedAnimal = null;

    public void setValues(Canvas canvas) {
        this.mapCanvas = canvas;
        this.mapCanvas.setOnMouseClicked(event -> {
            if (isPaused && worldMap != null) {
                double width = mapCanvas.getWidth();
                double height = mapCanvas.getHeight();
                Boundary bounds = worldMap.getCurrentBoundary();
                Vector2d lower = bounds.lowerLeft();
                Vector2d upper = bounds.upperRight();

                int cols = upper.getX() - lower.getX() + 1;
                int rows = upper.getY() - lower.getY() + 1;
                double cellWidth = width / cols;
                double cellHeight = height / rows;

                int clickedX = lower.getX() + (int) (event.getX() / cellWidth);
                int clickedY = upper.getY() - (int) (event.getY() / cellHeight);

                Vector2d pos = new Vector2d(clickedX, clickedY);
                WorldElement element = worldMap.objectAt(pos);
                if (element instanceof Animal) {
                    trackedAnimal = (Animal) element;
                    updateStats();
                    drawMap(worldMap);
                } else {
                    trackedAnimal = null;
                    updateStats();
                    drawMap(worldMap);
                }
            }
        });
    }

    @FXML
    private void onStopTrackingClicked() {
        trackedAnimal = null;
        updateStats();
        if (isPaused)
            drawMap(worldMap);
    }

    @FXML
    private void onPauseClicked() {
        if (simulation == null)
            return;

        if (isPaused) {
            simulation.resume();
            pauseButton.setText("Pause");
        } else {
            simulation.pause();
            pauseButton.setText("Resume");
        }
        isPaused = !isPaused;
    }

    @FXML
    private void onHighlightGenotypeChanged() {
        this.highlightDominantGenotype = highlightGenotypeCheckBox.isSelected();
        if (isPaused && simulation != null) {
            drawMap(simulation.getMap());
        }
    }

    @FXML
    private void onPrevDayClicked() {
        if (simulation != null && isPaused) {
            simulation.stepBackward();
        }
    }

    @FXML
    private void onNextDayClicked() {
        if (simulation != null && isPaused) {
            simulation.stepForward();
        }
    }

    public void setSimulation(Simulation simulation) {
        this.simulation = simulation;
        this.worldMap = simulation.getMap();
        this.statistics = simulation.getStatistics();
        this.seasonManager = simulation.getSeasonManager();
        this.worldMap.addObserver(this);
    }

    @Override
    public void mapChanged(DarwinMap worldMap, String message) {
        Platform.runLater(() -> {
            drawMap(worldMap);
            updateStats();
        });
    }

    private void updateStats() {
        if (seasonManager != null) {
            Season season = seasonManager.getCurrentSeason();
            seasonLabel.setText("Season: " + season);
            temperatureLabel.setText("Temp: " + seasonManager.getCurrentTemperature() + "°C");

            switch (season) {
                case SPRING:
                    seasonLabel.setTextFill(Color.FORESTGREEN);
                    temperatureLabel.setTextFill(Color.FORESTGREEN);
                    break;
                case SUMMER:
                    seasonLabel.setTextFill(Color.ORANGE);
                    temperatureLabel.setTextFill(Color.RED);
                    break;
                case AUTUMN:
                    seasonLabel.setTextFill(Color.BROWN);
                    temperatureLabel.setTextFill(Color.BROWN);
                    break;
                case WINTER:
                    seasonLabel.setTextFill(Color.BLUE);
                    temperatureLabel.setTextFill(Color.BLUE);
                    break;
            }
        }

        if (statistics != null) {
            animalCountLabel.setText(String.valueOf(statistics.getAnimalCount()));
            plantCountLabel.setText(String.valueOf(statistics.getPlantCount()));
            freeFieldsLabel.setText(String.valueOf(statistics.getFreeFieldsCount()));
            avgEnergyLabel.setText(String.format("%.2f", statistics.getAverageEnergy()));
            avgLifespanLabel.setText(String.format("%.2f", statistics.getAverageLifespan()));
            avgChildrenLabel.setText(String.format("%.2f", statistics.getAverageChildrenCount()));
            dayLabel.setText(String.valueOf(simulation.getDay()));
        }

        if (trackedAnimal != null) {
            trackedEnergyLabel.setText(String.valueOf(trackedAnimal.getEnergy()));
            trackedGenomeLabel.setText(trackedAnimal.getGenome().toString());
            trackedActiveGeneLabel.setText(String.valueOf(trackedAnimal.getActiveGeneIndex()));
            trackedPlantsLabel.setText(String.valueOf(trackedAnimal.getPlantsEaten()));
            trackedChildrenLabel.setText(String.valueOf(trackedAnimal.getChildrenCount()));
            trackedDescendantsLabel.setText(String.valueOf(trackedAnimal.getDescendantsCount()));
            trackedAgeLabel.setText(String.valueOf(trackedAnimal.getAge()));
            trackedDeathLabel.setText(
                    trackedAnimal.getDeathDay() != null ? String.valueOf(trackedAnimal.getDeathDay()) : "Alive");
        } else {
            trackedEnergyLabel.setText("-");
            trackedGenomeLabel.setText("-");
            trackedActiveGeneLabel.setText("-");
            trackedPlantsLabel.setText("-");
            trackedChildrenLabel.setText("-");
            trackedDescendantsLabel.setText("-");
            trackedAgeLabel.setText("-");
            trackedDeathLabel.setText("-");
        }
    }

    private void drawMap(DarwinMap worldMap) {
        if (worldMap == null || mapCanvas == null)
            return;

        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        double width = mapCanvas.getWidth();
        double height = mapCanvas.getHeight();

        if (seasonManager != null) {
            switch (seasonManager.getCurrentSeason()) {
                case SPRING:
                    gc.setFill(Color.web("#e6ffe6"));
                    break;
                case SUMMER:
                    gc.setFill(Color.web("#ffffcc"));
                    break;
                case AUTUMN:
                    gc.setFill(Color.web("#ffe6cc"));
                    break;
                case WINTER:
                    gc.setFill(Color.web("#f0f8ff"));
                    break;
            }
            gc.fillRect(0, 0, width, height);
        } else {
            gc.clearRect(0, 0, width, height);
        }
        //rysowanie dżungli
        double maxY = height * 0.2;
        double minY = (height-maxY)/2;
        gc.setFill(Color.web("#0000ff"));
        gc.fillRect(0,minY,width,maxY);

        java.util.Set<String> dominantGenotypes = new java.util.HashSet<>();
        if (highlightDominantGenotype && statistics != null) {
            java.util.Map<String, Integer> top = statistics.getTopGenotypes();
            if (!top.isEmpty()) {
                java.util.Iterator<java.util.Map.Entry<String, Integer>> it = top.entrySet().iterator();
                if (it.hasNext()) {
                    java.util.Map.Entry<String, Integer> first = it.next();
                    dominantGenotypes.add(first.getKey());
                    int max = first.getValue();
                    while (it.hasNext()) {
                        java.util.Map.Entry<String, Integer> next = it.next();
                        if (next.getValue() == max) {
                            dominantGenotypes.add(next.getKey());
                        }
                    }
                }
            }
        }

        Boundary bounds = worldMap.getCurrentBoundary();
        Vector2d lower = bounds.lowerLeft();
        Vector2d upper = bounds.upperRight();

        int cols = upper.getX() - lower.getX() + 1;
        int rows = upper.getY() - lower.getY() + 1;

        double cellWidth = width / cols;
        double cellHeight = height / rows;

        for (WorldElement element : worldMap.getElements()) {
            Vector2d pos = element.getPosition();
            double x = (pos.getX() - lower.getX()) * cellWidth;
            double y = (upper.getY() - pos.getY()) * cellHeight;

            if (element.isAnimal()) {
                Animal animal = (Animal) element;
                Color baseColor = Color.RED;

                if (highlightDominantGenotype && dominantGenotypes.contains(animal.getGenome().toString())) {
                    baseColor = Color.BLUE;
                }

                if (trackedAnimal != null && animal.equals(trackedAnimal)) {
                    baseColor = Color.MAGENTA;
                }

                double maxEnergy = 20.0;
                if (simulation != null) {
                    maxEnergy = simulation.getConfig().startEnergy();
                }

                double opacity = Math.min(1.0, (double) animal.getEnergy() / maxEnergy);
                opacity = Math.max(0.2, opacity);

                gc.setFill(baseColor.deriveColor(0, 1, 1, opacity));
                gc.fillOval(x, y, cellWidth, cellHeight);

            } else {

                if (element instanceof Plant) {
                    Plant plant = (Plant) element;
                    if (plant.getEnergyValue() > 5) {
                        gc.setFill(Color.DARKGREEN);
                    } else {
                        gc.setFill(Color.FORESTGREEN);
                    }
                } else {
                    gc.setFill(Color.GREEN);
                }
                gc.fillRect(x, y, cellWidth, cellHeight);
            }
        }

        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(0.5);
        for (int i = 0; i <= cols; i++)
            gc.strokeLine(i * cellWidth, 0, i * cellWidth, height);
        for (int i = 0; i <= rows; i++)
            gc.strokeLine(0, i * cellHeight, width, i * cellHeight);
    }
}
