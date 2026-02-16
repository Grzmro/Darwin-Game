package agh.ics.oop.model;

import java.util.*;

public class SimulationStatistics {
    private static final int TOP_GENOTYPES_LIMIT = 3;
    private final DarwinMap map;
    private final List<Animal> deadAnimals = Collections.synchronizedList(new ArrayList<>());

    public SimulationStatistics(DarwinMap map) {
        this.map = map;
    }

    public void recordDeath(Animal animal) {
        deadAnimals.add(animal);
    }

    public int getAnimalCount() {
        return map.getAllAnimals().size();
    }

    public int getPlantCount() {
        return map.getAllPlants().size();
    }

    public int getFreeFieldsCount() {
        return map.getFreeFieldsCount();
    }

    public double getAverageEnergy() {
        List<Animal> animals = map.getAllAnimals();
        if (animals.isEmpty())
            return 0.0;
        return animals.stream()
                .mapToInt(Animal::getEnergy)
                .average()
                .orElse(0.0);
    }

    public double getAverageLifespan() {
        if (deadAnimals.isEmpty())
            return 0.0;
        return deadAnimals.stream()
                .mapToInt(Animal::getAge)
                .average()
                .orElse(0.0);
    }

    public double getAverageChildrenCount() {
        List<Animal> animals = map.getAllAnimals();
        if (animals.isEmpty())
            return 0.0;
        double totalChildren = 0;
        for (Animal animal : animals) {
            totalChildren += animal.getChildrenCount();
        }
        return totalChildren / animals.size();
    }

    public Map<String, Integer> getTopGenotypes() {
        Map<String, Integer> genotypeCounts = new HashMap<>();

        for (Animal animal : map.getAllAnimals()) {
            String genotype = animal.getGenome().toString();
            genotypeCounts.put(genotype, genotypeCounts.getOrDefault(genotype, 0) + 1);
        }
        // Tworzymy listę par (genotyp, liczba wystąpień)
        List<Map.Entry<String, Integer>> list = new ArrayList<>(genotypeCounts.entrySet());
        // Sortujemy malejąco po liczbie wystąpień
        list.sort((o1, o2) -> o2.getValue().compareTo(o1.getValue()));
        // Bierzemy TOP_GENOTYPES_LIMIT najpopularniejszych genotypów
        Map<String, Integer> top = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(TOP_GENOTYPES_LIMIT, list.size()); i++) {
            Map.Entry<String, Integer> entry = list.get(i);
            top.put(entry.getKey(), entry.getValue());
        }
        return top;
    }

    public List<Animal> getDeadAnimals() {
        // zwracamy kopię listy, żeby nie można było modyfikować oryginalnej listy
        return new ArrayList<>(deadAnimals);
    }

    public void setDeadAnimals(List<Animal> deadAnimals) {
        this.deadAnimals.clear();
        this.deadAnimals.addAll(deadAnimals);
    }
}
