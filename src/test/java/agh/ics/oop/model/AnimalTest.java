package agh.ics.oop.model;

import agh.ics.oop.model.exceptions.IncorrectPositionException;
import agh.ics.oop.model.util.Vector2d;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {
    private final Comparator<Animal> animalComparator = Comparator.comparingInt(Animal::getEnergy)
            .thenComparingInt(Animal::getAge)
            .thenComparingInt(Animal::getChildrenCount);

    private void setAnimalDirection(Animal animal, MapDirection direction) {
        try {
            Field field = Animal.class.getDeclaredField("direction");
            field.setAccessible(true);
            field.set(animal, direction);
        } catch (Exception e) {
            throw new RuntimeException("Nie udało się ustawić kierunku w teście", e);
        }
    }

    private void setField(Object object, String fieldName, int value) {
        try {
            Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(object, value);
        } catch (Exception e) {
            throw new RuntimeException("Nie udało się ustawić pola: " + fieldName, e);
        }
    }

    @Test
    void moveAnimal() throws IncorrectPositionException {
        DarwinMap map = new DarwinMap(5, 5);
        Genome gen = new Genome(List.of(0, 0, 0, 0, 0));
        Vector2d vec = new Vector2d(2, 2);
        Animal animal = new Animal(vec, 50, gen);
        setAnimalDirection(animal, MapDirection.NORTH);

        map.place(animal);
        map.move(animal);

        assertEquals(new Vector2d(2, 3), animal.getPosition());
        assertEquals(MapDirection.NORTH, animal.getDirection());
    }

    @Test
    void moveAnimalWithRotation() throws IncorrectPositionException {
        DarwinMap map = new DarwinMap(5, 5);
        Genome gen = new Genome(List.of(1, 0, 0, 0, 0));
        Vector2d vec = new Vector2d(2, 2);
        Animal animal = new Animal(vec, 50, gen);
        setAnimalDirection(animal, MapDirection.NORTH);

        map.place(animal);
        map.move(animal);

        assertEquals(new Vector2d(3, 3), animal.getPosition());
        assertEquals(MapDirection.NORTHEAST, animal.getDirection());
    }

    @Test
    void moveAnimalBounce() throws IncorrectPositionException {
        DarwinMap map = new DarwinMap(5, 5);
        Genome gen = new Genome(List.of(0, 0, 0, 0, 0));
        Vector2d vec = new Vector2d(2, 4);
        Animal animal = new Animal(vec, 50, gen);
        setAnimalDirection(animal, MapDirection.NORTH);

        map.place(animal);
        map.move(animal);

        assertEquals(new Vector2d(2, 4), animal.getPosition());
        assertEquals(MapDirection.SOUTH, animal.getDirection());
    }

    @Test
    void moveAnimalWrap() throws IncorrectPositionException {
        DarwinMap map = new DarwinMap(5, 5);
        Genome gen = new Genome(List.of(0, 0, 0, 0, 0));
        Vector2d vec = new Vector2d(4, 2);
        Animal animal = new Animal(vec, 50, gen);
        setAnimalDirection(animal, MapDirection.EAST);

        map.place(animal);
        map.move(animal);

        assertEquals(new Vector2d(0, 2), animal.getPosition());
        assertEquals(MapDirection.EAST, animal.getDirection());
    }

    @Test
    void testEnergy() {
        Animal animal = new Animal(new Vector2d(2, 2), 50, Genome.random(8));
        Plant plant = new Plant(new Vector2d(1, 1), 5);

        animal.eatPlant(plant);

        assertEquals(55, animal.getEnergy());
        assertEquals(1, animal.getPlantsEaten());
    }

    @Test
    void testDeath() {
        Animal animal = new Animal(new Vector2d(2, 2), 50, Genome.random(8));
        animal.consumeEnergy(50);

        assertEquals(0, animal.getEnergy());
        assertEquals(true, animal.isDead());
    }

    @Test
    void testPriority() {
        Vector2d vec = new Vector2d(2, 2);
        Animal weakAnimal = new Animal(vec, 50, Genome.random(8));
        setField(weakAnimal, "age", 10);
        setField(weakAnimal, "childrenCount", 10);

        Animal animal = new Animal(vec, 50, Genome.random(8));
        setField(animal, "age", 13);
        setField(animal, "childrenCount", 10);

        Animal animal2 = new Animal(vec, 50, Genome.random(8));
        setField(animal2, "age", 13);
        setField(animal2, "childrenCount", 15);

        Animal strongAnimal = new Animal(vec, 60, Genome.random(8));
        setField(strongAnimal, "age", 10);
        setField(strongAnimal, "childrenCount", 10);

        List<Animal> animals = Arrays.asList(weakAnimal, animal, animal2, strongAnimal);

        Animal winner = animals.stream().max(animalComparator).orElse(null);
        assertEquals(strongAnimal, winner, "Zwierzę z większą energią powinno wygrać");

        animals = Arrays.asList(weakAnimal, animal, animal2);
        winner = animals.stream().max(animalComparator).orElse(null);
        assertEquals(animal2, winner);

        animals = Arrays.asList(weakAnimal, animal);
        winner = animals.stream().max(animalComparator).orElse(null);
        assertEquals(animal, winner);
    }

}