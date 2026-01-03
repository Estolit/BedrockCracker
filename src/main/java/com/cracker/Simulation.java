package com.cracker;

import com.cracker.Cracker.pillarData;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.Rand;

public class Simulation {
	
	public static int advanceTimes;
	
    public static long simulate(Rand random, int inputgameticks, pillarData pillar) {
            for (int gametick = 0; gametick < inputgameticks; gametick++) {

                /* TICK PHASES
                biomeSourceSim(random);
                timeOfDaySim(random);
                mobSpawningSim(random);
                chunkSourceSim(random);
                doScheduledTicksSim(random);
                tickChunksSim(random);
                chunkMapSim(random);
                villagesSim(random);
                villageSiegeSim(random);
                portalForcerSim(random);
                doBlockEventsSim(random);
                playerManagerSim(random);
                tickablesSim(random);
                tickEntitiesSim(random);
                 */
            }

            simulateMachine(random);

            // We might need to simulate some extra gametick phases here

            boolean success = false;
            int advance = 0;

            Rand helper = Rand.ofInternalSeed(Cracker.lcg, random.getSeed());
            long target = 0L;
            while (!success) {

                random.setInternalSeed(helper.getSeed());

                target = random.getSeed();

                simulatePopulation(random);

                if (random.nextInt(5) == 0
                    && random.nextInt(16) == pillar.x()
                    && random.nextInt(16) == pillar.z()
                    && random.nextInt(32) == pillar.height()) {
                    if (!pillar.forceWidth() || random.nextInt(4) == pillar.width()) {
                        success = true;
                    }
                }
                advance++;
                helper.advance(1);

            }
            advanceTimes = advance;
            long THE_SEED = target ^ 0x5DEECE66DL;
            System.out.println("target internal is: " + target);
            System.out.println("target scrambled is: " + THE_SEED + "L");
            return target;
    }

    private static void simulatePopulation(Rand random) {
        int dirtSize = 33;
        int dirtCount = 10;
        int dirtMinHeight = 0;
        int dirtMaxHeight = 256;
        int gravelSize = 33;
        int gravelCount = 8;
        int gravelMinHeight = 0;
        int gravelMaxHeight = 256;
        int graniteSize = 33;
        int graniteCount = 10;
        int graniteMinHeight = 0;
        int graniteMaxHeight = 80;
        int dioriteSize = 33;
        int dioriteCount = 10;
        int dioriteMinHeight = 0;
        int dioriteMaxHeight = 80;
        int andesiteSize = 33;
        int andesiteCount = 10;
        int andesiteMinHeight = 0;
        int andesiteMaxHeight = 80;
        int coalSize = 17;
        int coalCount = 20;
        int coalMinHeight = 0;
        int coalMaxHeight = 128;
        int ironSize = 9;
        int ironCount = 20;
        int ironMinHeight = 0;
        int ironMaxHeight = 64;
        int goldSize = 9;
        int goldCount = 2;
        int goldMinHeight = 0;
        int goldMaxHeight = 32;
        int redstoneSize = 8;
        int redstoneCount = 8;
        int redstoneMinHeight = 0;
        int redstoneMaxHeight = 16;
        int diamondSize = 8;
        int diamondCount = 1;
        int diamondMinHeight = 0;
        int diamondMaxHeight = 16;
        int lapisSize = 7;
        int lapisCount = 1;
        int lapisSpread = 16;

        // --- Dirt ---
        for (int i = 0; i < dirtCount; i++) {
            random.nextInt(16);
            random.nextInt(dirtMaxHeight - dirtMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < dirtSize; ++l) {
                random.nextDouble();
            }
        }

// --- Gravel ---
        for (int i = 0; i < gravelCount; i++) {
            random.nextInt(16);
            random.nextInt(gravelMaxHeight - gravelMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < gravelSize; ++l) {
                random.nextDouble();
            }
        }

// --- Granite ---
        for (int i = 0; i < graniteCount; i++) {
            random.nextInt(16);
            random.nextInt(graniteMaxHeight - graniteMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < graniteSize; ++l) {
                random.nextDouble();
            }
        }

// --- Diorite ---
        for (int i = 0; i < dioriteCount; i++) {
            random.nextInt(16);
            random.nextInt(dioriteMaxHeight - dioriteMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < dioriteSize; ++l) {
                random.nextDouble();
            }
        }

// --- Andesite ---
        for (int i = 0; i < andesiteCount; i++) {
            random.nextInt(16);
            random.nextInt(andesiteMaxHeight - andesiteMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < andesiteSize; ++l) {
                random.nextDouble();
            }
        }

// --- Coal ---
        for (int i = 0; i < coalCount; i++) {
            random.nextInt(16);
            random.nextInt(coalMaxHeight - coalMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < coalSize; ++l) {
                random.nextDouble();
            }
        }

// --- Iron ---
        for (int i = 0; i < ironCount; i++) {
            random.nextInt(16);
            random.nextInt(ironMaxHeight - ironMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < ironSize; ++l) {
                random.nextDouble();
            }
        }

// --- Gold ---
        for (int i = 0; i < goldCount; i++) {
            random.nextInt(16);
            random.nextInt(goldMaxHeight - goldMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < goldSize; ++l) {
                random.nextDouble();
            }
        }

// --- Redstone ---
        for (int i = 0; i < redstoneCount; i++) {
            random.nextInt(16);
            random.nextInt(redstoneMaxHeight - redstoneMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < redstoneSize; ++l) {
                random.nextDouble();
            }
        }

// --- Diamond ---
        for (int i = 0; i < diamondCount; i++) {
            random.nextInt(16);
            random.nextInt(diamondMaxHeight - diamondMinHeight);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for(int l = 0; l < diamondSize; ++l) {
                random.nextDouble();
            }
        }

// --- Lapis (special case: genStandardOre2) ---
        for (int i = 0; i < lapisCount; i++) {
            random.nextInt(16);
            random.nextInt(lapisSpread);
            random.nextInt(lapisSpread);
            random.nextInt(16);
            random.nextFloat();
            random.nextInt(3);
            random.nextInt(3);
            for (int l = 0; l < lapisSize; ++l) {
                random.nextDouble();
            }
        }
    }

    private static void simulateMachine(Rand random) {

    }

}