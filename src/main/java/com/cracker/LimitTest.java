package com.cracker;

import java.io.*;
import java.util.concurrent.*;

import com.seedfinding.latticg.util.LCG;
import com.seedfinding.latticg.util.Rand;

public class LimitTest {
	
	public static LCG lcg = LCG.JAVA;

    public static void main(String[] args) throws InterruptedException {

        File outputFolder = new File("delayData");
        if (!outputFolder.exists()) outputFolder.mkdir();

        int threads = Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        for (int renderDistance = 27; renderDistance <= 32; renderDistance++) {
            for (boolean pillarFlag : new boolean[]{false, true}) {

                final int rd = renderDistance;
                final boolean pf = pillarFlag;

                executor.submit(() -> runTest(rd, pf, outputFolder));
            }
        }

        executor.shutdown();
        executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

        System.out.println("All simulations finished.");
    }

    private static void runTest(int renderDistance, boolean widthFlag, File outputFolder) {

        int inputGameticks = 1;

        pillarData pillar = new pillarData(1, 1, 6, 2, widthFlag);

        String fileName = "render_distance_" + renderDistance
                + "_pillar_" + widthFlag + ".csv";

        File csvFile = new File(outputFolder, fileName);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {

            writer.write("limit,delay");
            writer.newLine();

            for (int limit = 1; limit <= 1000; limit++) {

                long seed = ThreadLocalRandom.current().nextLong(1L << 48);
                Rand random = Rand.ofInternalSeed(lcg, seed);

                double delay = Simulation.simulate(random, inputGameticks, pillar, renderDistance, limit);

                writer.write(limit + "," + delay);
                writer.newLine();
            }

            System.out.println(
                    "Finished RD=" + renderDistance +
                    " | pillar=" + widthFlag +
                    " | thread=" + Thread.currentThread().getName()
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static final class pillarData {
    	
        private final int x;
        private final int z;
        private final int height;
        private final int width;
        private final boolean forceWidth;
        
        public pillarData(int x, int z, int height, int width, boolean forceWidth) {
            this.x = x;
            this.z = z;
            this.height = height;
            this.width = width;
            this.forceWidth = forceWidth;
        }
        
        public int x() { return x; }
        public int z() { return z; }
        public int height() { return height; }
        public int width() { return width; }
        public boolean forceWidth() { return forceWidth; }
    }
}


