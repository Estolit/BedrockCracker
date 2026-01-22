package com.cracker;

import java.io.*;
import java.util.*;

public class DataAnalysis {

    public static void main(String[] args) {
        File inputFolder = new File("delayData");
        File[] files = inputFolder.listFiles((dir, name) -> name.endsWith(".csv"));

        if (files == null || files.length == 0) {
            System.out.println("No CSV files found in 'delayData'!");
            return;
        }

        File outputFolder = new File("summaryData");
        if (!outputFolder.exists()) outputFolder.mkdir();

        Map<Integer, List<Double>> falseDelays = new TreeMap<>();
        Map<Integer, List<Double>> trueDelays = new TreeMap<>();

        for (File file : files) {
            boolean pillarFlag = file.getName().contains("pillar_true");
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                boolean firstLine = true;

                while ((line = br.readLine()) != null) {
                    if (firstLine) { firstLine = false; continue; }
                    String[] parts = line.split(",");
                    if (parts.length < 2) continue;

                    int limit = Integer.parseInt(parts[0]);
                    double delay = Double.parseDouble(parts[1]);

                    Map<Integer, List<Double>> targetMap = pillarFlag ? trueDelays : falseDelays;
                    targetMap.computeIfAbsent(limit, k -> new ArrayList<>()).add(delay);
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        writeSummaryCSV(new File(outputFolder, "pillar_false_summary.csv"), falseDelays);
        writeSummaryCSV(new File(outputFolder, "pillar_true_summary.csv"), trueDelays);

        System.out.println("Summary CSVs created in 'summary_csvs' folder.");
    }

    private static void writeSummaryCSV(File csvFile, Map<Integer, List<Double>> dataMap) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {
            writer.write("limit,averageDelay,highDelays");
            writer.newLine();

            for (int limit : dataMap.keySet()) {
                List<Double> delays = dataMap.get(limit);
                double sum = 0;
                int highCount = 0;

                for (double d : delays) {
                    sum += d;
                    if (d >= 5900) highCount++;
                }

                double avg = sum / delays.size();
                writer.write(limit + "," + avg + "," + highCount);
                writer.newLine();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
