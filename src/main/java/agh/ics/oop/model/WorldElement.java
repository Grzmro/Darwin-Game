package agh.ics.oop.model;

import agh.ics.oop.model.util.Vector2d;

public interface WorldElement {
    Vector2d getPosition();

    String toString();

    default boolean isAnimal() {
        return false;
    }
}
