package agh.ics.oop.model;

import agh.ics.oop.model.util.Vector2d;
import java.util.ArrayList;
import java.util.List;

public class Animal implements WorldElement {
    private MapDirection direction;
    private Vector2d position;
    private Genome genome;
    private int energy;
    private int activeGeneIndex;
    private int age;
    private int childrenCount;
    private int plantsEaten;
    private Integer deathDay;
    private final List<Animal> children = new ArrayList<>();

    public Animal(Vector2d position, int initialEnergy, Genome genome) {
        this.position = position;
        this.energy = initialEnergy;
        this.genome = genome;
        this.direction = MapDirection.random();
        this.activeGeneIndex = 0;
        this.age = 0;
        this.childrenCount = 0;
        this.plantsEaten = 0;
        this.deathDay = null;
    }

    public Animal(Vector2d position) {
        this(position, 10, Genome.random(5));
    }

    public Animal(Animal other) {
        this.position = other.position;
        this.energy = other.energy;
        this.genome = other.genome;
        this.direction = other.direction;
        this.activeGeneIndex = other.activeGeneIndex;
        this.age = other.age;
        this.childrenCount = other.childrenCount;
        this.plantsEaten = other.plantsEaten;
        this.deathDay = other.deathDay;
    }

    public Animal copy() {
        return new Animal(this);
    }

    public void move(DarwinMap map) {
        int gene = genome.getGene(activeGeneIndex);
        direction = direction.rotate(gene);
        Vector2d unitVector = direction.toUnitVector();
        Vector2d newPosition = position.add(unitVector);

        if (newPosition.getY() < 0 || newPosition.getY() >= map.getHeight()) {
            direction = direction.reverse();
        } else {
            this.position = map.wrapPosition(newPosition);
        }
        activeGeneIndex = (activeGeneIndex + 1) % genome.getLength();
    }

    public void eatPlant(Plant plant) {
        energy += plant.getEnergyValue();
        plantsEaten++;
    }

    public void consumeEnergy(int amount) {
        energy -= amount;
    }

    public void incrementAge() {
        age++;
    }

    public boolean isDead() {
        return energy <= 0;
    }

    public void markDead(int currentDay) {
        this.deathDay = currentDay;
    }

    public boolean canReproduce(int requiredEnergy) {
        return energy >= requiredEnergy;
    }

    public void addChild(Animal child) {
        this.children.add(child);
        this.childrenCount++;
    }

    public int getDescendantsCount() {
        java.util.Set<Animal> descendants = new java.util.HashSet<>();
        collectDescendants(descendants);
        return descendants.size();
    }

    private void collectDescendants(java.util.Set<Animal> descendants) {
        for (Animal child : children) {
            if (descendants.add(child)) {
                child.collectDescendants(descendants);
            }
        }
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    @Override
    public Vector2d getPosition() {
        return position;
    }

    public MapDirection getDirection() {
        return direction;
    }

    public int getEnergy() {
        return energy;
    }

    public int getActiveGeneIndex() {
        return activeGeneIndex;
    }

    public Genome getGenome() {
        return genome;
    }

    public int getAge() {
        return age;
    }

    public int getChildrenCount() {
        return childrenCount;
    }

    public int getPlantsEaten() {
        return plantsEaten;
    }

    public Integer getDeathDay() {
        return deathDay;
    }

    @Override
    public boolean isAnimal() {
        return true;
    }

    @Override
    public String toString() {
        return "A";
    }
}
