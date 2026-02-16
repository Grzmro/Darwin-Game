package agh.ics.oop.model;

import java.util.List;

public record SimulationState(
    int day,
    List<Animal> animals,
    List<Plant> plants,
    Season season,
    int temperature,
    List<Animal> deadAnimals
) {}
