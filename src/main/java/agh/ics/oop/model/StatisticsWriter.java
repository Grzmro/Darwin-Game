package agh.ics.oop.model;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.IOException;
import java.io.FileWriter;

public class StatisticsWriter {
    private static final String SEPARATOR = ";";
    private PrintWriter writer;

    public StatisticsWriter() {
        //nazwę pliku na podstawie daty i czasu
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String fileName = "statistics_" + timestamp + ".csv";

        try {
            this.writer = new PrintWriter(new FileWriter(fileName));
            writeHeader();
        } catch (IOException e) {
            System.err.println("Nie udało się utworzyć pliku CSV: " + e.getMessage());
        }
    }

    private void writeHeader() {
        if (writer != null) {
            writer.println(String.join(SEPARATOR,
                    "Day",
                    "Animals",
                    "Plants",
                    "FreeFields",
                    "AvgEnergy",
                    "AvgLifespan",
                    "AvgChildren"
            ));
            writer.flush();
        }
    }

    public void save(int day, SimulationStatistics stats) {
        if (writer != null) {
            String line = String.join(SEPARATOR,
                    String.valueOf(day),
                    String.valueOf(stats.getAnimalCount()),
                    String.valueOf(stats.getPlantCount()),
                    String.valueOf(stats.getFreeFieldsCount()),
                    String.format(java.util.Locale.GERMANY, "%.2f", stats.getAverageEnergy()),// żeby część dziesietna była po przecinku
                    String.format(java.util.Locale.GERMANY, "%.2f", stats.getAverageLifespan()),
                    String.format(java.util.Locale.GERMANY, "%.2f", stats.getAverageChildrenCount())
            );
            writer.println(line);
            // writer.flush(); //flush wymusza zapis na dysku, nawet jeżeli jest to w pamięci podręcznej
        }
    }

    public void close() {
        if (writer != null) {
            writer.close();
        }
    }
}
