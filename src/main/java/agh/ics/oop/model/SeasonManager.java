package agh.ics.oop.model;

import agh.ics.oop.model.config.SeasonManagerConfig;

public class SeasonManager {
    private final SeasonManagerConfig config;
    private final int seasonDuration;
    private final int cycleLength;
    private int day = 0;
    private Season currentSeason = Season.SUMMER;
    private int currentTemperature = 20;
    private final java.util.Random random = new java.util.Random();

    public SeasonManager(SeasonManagerConfig config) {
        this.config = config;
        this.seasonDuration = config.seasonDuration();
        this.cycleLength = seasonDuration * 4;
    }

    public void nextDay() {
        day++;
        int cycleDay = day % cycleLength;
        updateSeason(cycleDay);
        updateTemperature(cycleDay);
    }

    private void updateSeason(int cycleDay) {
        if (cycleDay < seasonDuration) {
            currentSeason = Season.SPRING;
        } else if (cycleDay < seasonDuration * 2) {
            currentSeason = Season.SUMMER;
        } else if (cycleDay < seasonDuration * 3) {
            currentSeason = Season.AUTUMN;
        } else {
            currentSeason = Season.WINTER;
        }
    }

    private void updateTemperature(int cycleDay) {
        int dayInSeason = cycleDay % seasonDuration;
        double progress = (double) dayInSeason / seasonDuration;

        currentTemperature = switch (currentSeason) {
            case SPRING -> (int) (config.springStartTemp()
                    + ((config.springEndTemp() - config.springStartTemp()) * progress));
            case SUMMER -> (int) (config.minSummerTemp()
                    + ((config.maxSummerTemp() - config.minSummerTemp()) * Math.sin(progress * Math.PI)));
            case AUTUMN -> (int) (config.autumnStartTemp()
                    - ((config.autumnStartTemp() - config.autumnEndTemp()) * progress));
            case WINTER -> (int) (config.winterMaxTemp()
                    - ((config.winterMaxTemp() - config.minWinterTemperature()) * Math.cos(progress * Math.PI)));
        };

        currentTemperature += random.nextInt(5) - 2;
    }

    public Season getCurrentSeason() {
        return currentSeason;
    }

    public int getCurrentTemperature() {
        return currentTemperature;
    }

    public void restoreState(int day, Season season, int temp) {
        this.day = day;
        this.currentSeason = season;
        this.currentTemperature = temp;
    }
}
