package com.cracker;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;

import com.cracker.Cracker.pillarData;
import com.seedfinding.latticg.util.LCG;
import com.seedfinding.latticg.util.Rand;

public class LimitTest {

    public static void main(String[] args) {
    	
        File outputFolder = new File("delayData");
        if (!outputFolder.exists()) outputFolder.mkdir();

        for (int renderDistance = 2; renderDistance <= 32; renderDistance++) {
            runTestForRenderDistance(renderDistance, outputFolder);
        }
    }

    private static void runTestForRenderDistance(int renderDistance, File outputFolder) {

        LCG lcg = LCG.JAVA;

        int inputGameticks = 1;

        for (boolean pillarFlag : new boolean[]{false, true}) { // Run twice: forceWidth true and false.

            pillarData pillar = new Cracker.pillarData(1, 1, 6, 2, pillarFlag);

            String fileName = "render_distance_" + renderDistance // Write the .csv into the repo.
                    + "_pillar_" + pillarFlag + ".csv";
            
            File csvFile = new File(outputFolder, fileName);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {

                writer.write("limit,delay");
                writer.newLine();

                for (int limit = 1; limit <= 1000; limit++) {

                	long seed = ThreadLocalRandom.current().nextLong(1L << 48);

                    Rand random = Rand.ofInternalSeed(lcg, seed);

                    Simulation.simulate(random, inputGameticks, pillar);

                    double delay = Simulation.gametickDelay;

                    writer.write(limit + "," + delay); // Write the pair of values inside the .csv
                    writer.newLine();
                }

                System.out.println(
                        "Finished render distance " + renderDistance +
                        " | pillarFlag=" + pillarFlag
                );

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
