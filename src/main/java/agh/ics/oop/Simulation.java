package agh.ics.oop;

import agh.ics.oop.model.*;
import agh.ics.oop.model.config.*;
import agh.ics.oop.model.util.*;
import java.util.*;

public class Simulation implements Runnable {
    private final DarwinMap map;
    private final SimulationConfig config;
    private final SeasonManager seasonManager;
    private final SimulationStatistics statistics;
    private final Deque<SimulationState> history = new ArrayDeque<>();
    private static final int MAX_HISTORY = 500;

    private volatile boolean running = true; // bez volatile wątek może sobie zapemiętać jedną wartość i nie reagować na
                                             // nowe
    private volatile boolean paused = false;
    private int days = 0;
    private StatisticsWriter statsSaver;

    public Simulation(SimulationConfig config) {
        this.config = config;
        this.map = new DarwinMap(config.width(), config.height());
        this.seasonManager = new SeasonManager(config.seasonsConfig());
        this.statistics = new SimulationStatistics(map);
        this.statsSaver = new StatisticsWriter();
        initialize();
    }

    private void initialize() {
        for (int i = 0; i < config.initialAnimals(); i++) {
            Vector2d position = new Vector2d(
                    (int) (Math.random() * config.width()),
                    (int) (Math.random() * config.height()));
            Animal animal = new Animal(
                    position,
                    config.startEnergy(),
                    Genome.random(config.genomeLength()));
            try {
                map.place(animal);
            } catch (Exception e) {
                System.err.println("Failed to place initial animal at " + position + ": " + e.getMessage());
            }
        }
    }

    @Override
    public void run() {
        try {
            while (running) {
                if (!paused) {
                    stepForward();
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        break;
                    }
                } else {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        } finally {
            if (statsSaver != null) {
                statsSaver.close();
                System.out.println("Plik zapisany");
            }
        }
    }

    public void stepForward() {
        saveHistory();
        statsSaver.save(days, statistics);
        simulateDay();
        map.mapChanged("");
    }

    public void stepBackward() {
        if (history.isEmpty())
            return;

        SimulationState state = history.pop();
        restoreState(state);
        map.mapChanged("");
    }

    private void saveHistory() {
        List<Animal> animalCopies = new ArrayList<>();
        for (Animal a : map.getAllAnimals()) {
            animalCopies.add(new Animal(a));
        }

        history.push(new SimulationState(
                days,
                animalCopies,
                map.getAllPlants(),
                seasonManager.getCurrentSeason(),
                seasonManager.getCurrentTemperature(),
                statistics.getDeadAnimals()));

        if (history.size() > MAX_HISTORY) {
            history.removeLast();
        }
    }

    private void restoreState(SimulationState state) {
        this.days = state.day();
        map.restoreState(state.animals(), state.plants());
        seasonManager.restoreState(state.day(), state.season(), state.temperature());
        statistics.setDeadAnimals(state.deadAnimals());
    }

    // Fasada dla metody simulateDay
    private void simulateDay() {
        days++;
        removeDeadAnimals();
        moveAnimals();
        consumePlants();
        reproduce();
        growPlants();
        seasonManager.nextDay();
        handleWinterEffects();
        applyDailyEnergyLoss();
        increaseAge();
    }

    private void increaseAge() {
        for (Animal animal : map.getAllAnimals()) {
            animal.incrementAge();
        }
    }

    private void removeDeadAnimals() {
        List<Animal> animals = new ArrayList<>(map.getAllAnimals());
        for (Animal animal : animals) {
            if (animal.isDead()) {
                animal.markDead(days);
                statistics.recordDeath(animal);
                map.removeAnimal(animal);
            }
        }
    }

    private void moveAnimals() {
        List<Animal> animals = new ArrayList<>(map.getAllAnimals());
        for (Animal animal : animals) {
            map.move(animal);
        }
    }

    private void consumePlants() {
        Map<Vector2d, List<Animal>> positions = new HashMap<>();
        for (Animal animal : map.getAllAnimals()) {
            positions.computeIfAbsent(animal.getPosition(), k -> new ArrayList<>()).add(animal);
        }

        Comparator<Animal> animalComparator = Comparator.comparingInt(Animal::getEnergy)
                .thenComparingInt(Animal::getAge)
                .thenComparingInt(Animal::getChildrenCount);

        for (Vector2d pos : positions.keySet()) {
            Plant plant = map.getPlantAt(pos);
            if (plant != null) {
                List<Animal> animalsHere = positions.get(pos);
                Collections.shuffle(animalsHere);

                Animal strongest = animalsHere.stream()
                        .max(animalComparator)
                        .orElse(animalsHere.get(0));

                strongest.eatPlant(plant);
                map.removePlant(pos);
            }
        }
    }

    private void reproduce() {
        Map<Vector2d, List<Animal>> positions = new HashMap<>();
        for (Animal animal : map.getAllAnimals()) {
            positions.computeIfAbsent(animal.getPosition(), k -> new ArrayList<>()).add(animal);
        }

        Comparator<Animal> animalComparator = Comparator.comparingInt(Animal::getEnergy)
                .thenComparingInt(Animal::getAge)
                .thenComparingInt(Animal::getChildrenCount);

        for (List<Animal> animalsHere : positions.values()) {
            if (animalsHere.size() >= 2) {
                Collections.shuffle(animalsHere);
                animalsHere.sort(animalComparator.reversed());

                Animal p1 = animalsHere.get(0);
                Animal p2 = animalsHere.get(1);

                if (p1.canReproduce(config.fullBellyEnergy()) && p2.canReproduce(config.fullBellyEnergy())) {
                    int energy1 = config.reproductionEnergyCost() / 2;
                    int energy2 = config.reproductionEnergyCost() - energy1;

                    p1.consumeEnergy(energy1);
                    p2.consumeEnergy(energy2);

                    Genome childGenome = Genome.crossover(
                            p1.getGenome(), p2.getGenome(),
                            p1.getEnergy(), p2.getEnergy(),
                            config.minMutations(), config.maxMutations());

                    Animal child = new Animal(p1.getPosition(), energy1 + energy2, childGenome);
                    p1.addChild(child);
                    p2.addChild(child);

                    try {
                        map.place(child);
                    } catch (Exception e) {
                        IO.println(e.getMessage());
                    }
                }
            }
        }
    }

    private void growPlants() {
        int plantsToGrow = config.dailyPlantGrowth();
        int plantEnergy = config.plantEnergy();
        Season season = seasonManager.getCurrentSeason();

        if (season == Season.SUMMER) {
            plantsToGrow *= 2;
            plantEnergy += 2;
        } else if (season == Season.WINTER) {
            plantsToGrow = plantsToGrow / 2;

        }

        for (int i = 0; i < plantsToGrow; i++) {
            Vector2d pos = map.getRandomPlantPosition();
            if (!map.isOccupied(pos)) {
                map.addPlant(new Plant(pos, plantEnergy));
            }
        }
    }

    private void handleWinterEffects() {
        if (seasonManager.getCurrentSeason() == Season.WINTER) {
            int temp = seasonManager.getCurrentTemperature();

            if (temp < 0) {

                int penalty = 1 + (Math.abs(temp) / 10);

                for (Animal animal : map.getAllAnimals()) {
                    if (map.countAnimalsNear(animal.getPosition(), config.seasonsConfig().huddleDistance()) < 2) {
                        animal.consumeEnergy(penalty);
                    }
                }
            }
        }
    }

    private void applyDailyEnergyLoss() {
        for (Animal animal : map.getAllAnimals()) {
            animal.consumeEnergy(config.dailyEnergyCost());
        }
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public DarwinMap getMap() {
        return map;
    }

    public SimulationStatistics getStatistics() {
        return statistics;
    }

    public SeasonManager getSeasonManager() {
        return seasonManager;
    }

    public int getDay() {
        return days;
    }

    public SimulationConfig getConfig() {
        return config;
    }
}
