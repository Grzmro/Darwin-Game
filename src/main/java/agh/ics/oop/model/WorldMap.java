package agh.ics.oop.model;

import agh.ics.oop.model.util.Vector2d;
import agh.ics.oop.model.util.Boundary;
import java.util.List;

public interface WorldMap {
    void place(Animal animal) throws Exception;

    void move(Animal animal);

    boolean isOccupied(Vector2d position);

    WorldElement objectAt(Vector2d position);

    List<WorldElement> getElements();

    Boundary getCurrentBoundary();

    int getId();

    void addObserver(MapChangeListener observer);

    void removeObserver(MapChangeListener observer);
}
