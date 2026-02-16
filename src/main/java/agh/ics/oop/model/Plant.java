package agh.ics.oop.model;

import agh.ics.oop.model.util.Vector2d;

public class Plant implements WorldElement {
    private final Vector2d position;
    private final int energyValue;

    public Plant(Vector2d position, int energyValue) {
        this.position = position;
        this.energyValue = energyValue;
    }

    @Override
    public Vector2d getPosition() {
        return position;
    }

    public int getEnergyValue() {
        return energyValue;
    }

    @Override
    public boolean isAnimal() {
        return false;
    }

    @Override
    public String toString() {
        return "*";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Plant other))
            return false;
        return this.position.equals(other.position);
    }

    @Override
    public int hashCode() {
        return position.hashCode();
    }
}
