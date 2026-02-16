package agh.ics.oop.model.config;

public record SeasonManagerConfig(
        int seasonDuration,
        int minWinterTemperature,
        int huddleDistance,
        int maxSummerTemp,
        int minSummerTemp,
        int springStartTemp,
        int springEndTemp,
        int autumnStartTemp,
        int autumnEndTemp,
        int winterMaxTemp) {
}
