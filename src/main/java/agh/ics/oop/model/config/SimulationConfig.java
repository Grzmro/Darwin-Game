package agh.ics.oop.model.config;

public record SimulationConfig(
                int width,
                int height,
                int initialPlants,
                int plantEnergy,
                int dailyPlantGrowth,
                int initialAnimals,
                int startEnergy,
                int dailyEnergyCost,
                int fullBellyEnergy,
                int reproductionEnergyCost,
                int minMutations,
                int maxMutations,
                int genomeLength,
                SeasonManagerConfig seasonsConfig) {
}
