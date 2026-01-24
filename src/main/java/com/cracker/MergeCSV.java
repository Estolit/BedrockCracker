package com.cracker;

import java.io.*;

public class MergeCSV {

    public static void main(String[] args) throws IOException {
        File folder = new File("delayData");
        File mergedFile = new File(folder, "merged.csv");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(mergedFile))) {
            writer.write("limit,delay,renderDistance,pillarWidth");
            writer.newLine();

            File[] csvFiles = folder.listFiles((dir, name) ->
                    name.endsWith(".csv") &&
                    name.startsWith("render_distance_") &&
                    name.contains("pillar_")
            );

            if (csvFiles == null || csvFiles.length == 0) {
                System.out.println("No simulation CSV files found!");
                return;
            }

            for (File csvFile : csvFiles) {
                String fileName = csvFile.getName();
                String[] parts = fileName.replace(".csv", "").split("_");

                if (parts.length < 5) {
                    System.out.println("Skipping file with unexpected name format: " + fileName);
                    continue;
                }

                int renderDistance;
                boolean pillarWidth;

                try {
                    renderDistance = Integer.parseInt(parts[2]);
                    pillarWidth = Boolean.parseBoolean(parts[4]);
                } catch (NumberFormatException e) {
                    System.out.println("Skipping file with invalid numbers: " + fileName);
                    continue;
                }

                try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
                    reader.readLine();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        writer.write(line + "," + renderDistance + "," + pillarWidth);
                        writer.newLine();
                    }
                }
            }
        }

        System.out.println("Merged CSV created at: " + mergedFile.getAbsolutePath());
    }
}
