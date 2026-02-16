package agh.ics.oop.model;

import agh.ics.oop.model.exceptions.IncorrectPositionException;
import agh.ics.oop.model.util.Vector2d;
import agh.ics.oop.model.util.Boundary;
import java.util.*;

public class DarwinMap implements WorldMap {
    private final int width;
    private final int height;
    private final int jungleStartY;
    private final int jungleEndY;
    private final Map<Vector2d, List<Animal>> animals;
    private final Map<Vector2d, Plant> plants;
    private final List<MapChangeListener> observers;
    private final UUID id;
    private final Random random;

    public DarwinMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.animals = new HashMap<>();
        this.plants = new HashMap<>();
        this.observers = new ArrayList<>();
        this.id = UUID.randomUUID();
        this.random = new Random();

        int jungleHeight = (int) (height * 0.2);
        this.jungleStartY = (height - jungleHeight) / 2;
        this.jungleEndY = jungleStartY + jungleHeight - 1;
    }

    public synchronized void place(Animal animal) throws IncorrectPositionException {
        Vector2d position = animal.getPosition();
        if (position.getX() < 0 || position.getX() >= width || position.getY() < 0 || position.getY() >= height) {
            throw new IncorrectPositionException(position);
        }
        addAnimal(animal);
    }

    private synchronized void addAnimal(Animal animal) {
        Vector2d position = animal.getPosition();
        if (!animals.containsKey(position)) {
            animals.put(position, new ArrayList<>());
        }
        animals.get(position).add(animal);
    }

    public synchronized void move(Animal animal) {
        Vector2d oldPosition = animal.getPosition();
        animal.move(this);
        Vector2d newPosition = animal.getPosition();

        if (!oldPosition.equals(newPosition)) {
            List<Animal> animalsAtOld = animals.get(oldPosition);
            if (animalsAtOld != null) {
                // Zabieram zwierzę z starej pozycji
                animalsAtOld.remove(animal);
                // Jeśli nie ma już zwierząt na tej pozycji usuwam ją
                if (animalsAtOld.isEmpty()) {
                    animals.remove(oldPosition);
                }
            }
            addAnimal(animal);
        }
    }

    public synchronized boolean isOccupied(Vector2d position) {
        return animals.containsKey(position) || plants.containsKey(position);
    }

    public synchronized WorldElement objectAt(Vector2d position) {
        List<Animal> animalsAtPos = animals.get(position);
        if (animalsAtPos != null && !animalsAtPos.isEmpty()) {
            return animalsAtPos.get(0);
        }
        return plants.get(position);
    }

    public synchronized List<WorldElement> getElements() {
        List<WorldElement> elements = new ArrayList<>();
        elements.addAll(getAllAnimals());
        elements.addAll(plants.values());
        return elements;
    }

    public Boundary getCurrentBoundary() {
        return new Boundary(new Vector2d(0, 0), new Vector2d(width - 1, height - 1));
    }

    public UUID getUuid() {
        return id;
    }

    @Override
    public int getId() {
        return id.hashCode();
    }

    public synchronized void addObserver(MapChangeListener observer) {
        observers.add(observer);
    }

    public synchronized void removeObserver(MapChangeListener observer) {
        observers.remove(observer);
    }

    public synchronized void mapChanged(String message) {
        for (MapChangeListener observer : observers) {
            observer.mapChanged(this, message);
        }
    }

    public Vector2d wrapPosition(Vector2d position) {
        int x = position.getX();
        int y = position.getY();

        x = ((x % width) + width) % width;

        y = Math.max(0, Math.min(height - 1, y));

        return new Vector2d(x, y);
    }

    public int getHeight() {
        return height;
    }

    public synchronized void removeAnimal(Animal animal) {
        Vector2d pos = animal.getPosition();
        List<Animal> anims = animals.get(pos);
        if (anims != null) {
            anims.remove(animal);
            if (anims.isEmpty()) {
                animals.remove(pos);
            }
        }
    }

    public synchronized List<Animal> getAllAnimals() {
        List<Animal> all = new ArrayList<>();
        for (List<Animal> list : animals.values()) {
            all.addAll(list);
        }
        return all;
    }

    public synchronized List<Plant> getAllPlants() {
        return new ArrayList<>(plants.values());
    }

    public synchronized void restoreState(List<Animal> newAnimals, List<Plant> newPlants) {
        animals.clear();
        plants.clear();

        for (Animal animal : newAnimals) {
            addAnimal(animal);
        }

        for (Plant plant : newPlants) {
            addPlant(plant);
        }
    }

    public synchronized List<Animal> getAnimalsAt(Vector2d position) {
        return animals.getOrDefault(position, Collections.emptyList());
    }

    public synchronized void addPlant(Plant plant) {
        plants.put(plant.getPosition(), plant);
    }

    public synchronized void removePlant(Vector2d position) {
        plants.remove(position);
    }

    public synchronized Plant getPlantAt(Vector2d position) {
        return plants.get(position);
    }

    public synchronized Vector2d getRandomPlantPosition() {
        boolean inJungle = random.nextDouble() < 0.8;
        int x = random.nextInt(width);
        int y;

        if (inJungle) {
            int jungleH = jungleEndY - jungleStartY + 1;
            if (jungleH > 0)
                y = jungleStartY + random.nextInt(jungleH);
            else
                y = random.nextInt(height);
        } else {
            int jungleH = jungleEndY - jungleStartY + 1;
            int steppeHeight = height - jungleH;
            if (steppeHeight <= 0)
                return new Vector2d(x, random.nextInt(height));

            int randomSteppeY = random.nextInt(steppeHeight);
            if (randomSteppeY < jungleStartY) {
                y = randomSteppeY;
            } else {
                y = jungleEndY + 1 + (randomSteppeY - jungleStartY);
            }
        }
        return new Vector2d(x, y);
    }

    public synchronized int countAnimalsNear(Vector2d position, int distance) {
        int count = 0;
        for (int dx = -distance; dx <= distance; dx++) {
            for (int dy = -distance; dy <= distance; dy++) {
                if (dx == 0 && dy == 0) {
                    // odejmujemy 1 bo nie liczymy samego siebie
                    count += getAnimalsAt(position).size() - 1;
                } else {
                    // dla pozostałych pól liczymy normalnie
                    Vector2d checkPos = wrapPosition(position.add(new Vector2d(dx, dy)));
                    count += getAnimalsAt(checkPos).size();
                }
            }
        }
        return count;
    }

    public synchronized int getFreeFieldsCount() {
        int occupied = animals.size() + plants.size();
        for (Vector2d pos : animals.keySet()) {
            if (plants.containsKey(pos))
                occupied--;
        }
        return Math.max(0, width * height - occupied);
    }
}
