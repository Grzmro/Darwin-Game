package agh.ics.oop.model.exceptions;

import agh.ics.oop.model.util.Vector2d;

public class IncorrectPositionException extends Exception {
    public IncorrectPositionException(Vector2d position) {
        super("Position " + position.toString() + "is not correct");
    }
}
