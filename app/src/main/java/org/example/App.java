package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class App {

    public static void main(String[] args) {
        String filePath = "../cheese_data.csv";

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));

            if (!lines.isEmpty()) {
                lines.remove(0);
            }

            int pasteurizedCount = 0;
            int rawCount = 0;
            int organicHighMoisture = 0;

            Map<String, Integer> milkTypeInCanada = new HashMap<>();

            for (String line : lines) {
                String[] columns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                if (columns.length < 10) continue;

                String milkTreatment = columns[9].trim().toLowerCase();
                if (milkTreatment.contains("pasteurized")) {
                    pasteurizedCount++;
                } else if (milkTreatment.contains("raw")) {
                    rawCount++;
                }

                try {
                    String organicStr = columns[6].trim();
                    String moistureStr = columns[3].trim();

                    if (organicStr.isEmpty() || moistureStr.isEmpty()) continue;

                    int organic = Integer.parseInt(organicStr);
                    double moisture = Double.parseDouble(moistureStr);

                    if (organic == 1 && moisture > 41.0) {
                        organicHighMoisture++;
                    }
                } catch (NumberFormatException e) {
                    continue;
                }

                String province = columns[1].trim();
                String milkType = columns[8].trim();

                if (!province.isEmpty()) {
                    milkTypeInCanada.put(milkType,
                            milkTypeInCanada.getOrDefault(milkType, 0) + 1);
                }
            }

            String mostCommonMilk = milkTypeInCanada.entrySet()
                    .stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("No Data");

            String output = "Pasteurized cheeses: " + pasteurizedCount + "\n"
                    + "Raw cheeses: " + rawCount + "\n"
                    + "Organic cheeses with >41% moisture: " + organicHighMoisture + "\n"
                    + "Most common milk type in Canada: " + mostCommonMilk + "\n";

            Files.write(Paths.get("output.txt"), output.getBytes());
            System.out.println("✅ Results written to output.txt");

        } catch (IOException e) {
            System.out.println("❌ Error reading file: " + e.getMessage());
        }
    }
}
