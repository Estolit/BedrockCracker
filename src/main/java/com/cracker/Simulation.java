package com.cracker;

import com.cracker.Cracker.pillarData;

public class Simulation {
	
	public static int advanceTimes;
	
    public static void simulate(Random random, int inputgameticks, pillarData pillar) {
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

        long baseSeed = random.getSeed();
        boolean success = false;
        int advance = 0;

        while (!success) {

            random.setSeed(baseSeed);
            random.skipSteps(advance);

            simulatePopulation(random);

            if (random.nextIntNonPowerOf2(5) == 0 
                && random.nextIntPowerOf2(16) == pillar.x()
                && random.nextIntPowerOf2(16) == pillar.z()
                && random.nextIntPowerOf2(32) == pillar.height()) {
            	if (!pillar.forceWidth() || random.nextIntPowerOf2(4) == pillar.width()) {
            		success = true;
            	}
            }
            advance++;
        }
        advanceTimes = advance;
    }

    private static void simulatePopulation(Random random) {
    }

    private static void simulateMachine(Random random) {
    }
}