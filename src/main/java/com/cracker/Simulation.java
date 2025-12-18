package com.cracker;

public class Simulation {

    // we can have a new class for each thing we want to crack, this one for tick phases

//    public static final class pillarData {
//        private final int x;
//        private final int y;
//        private final int z;
//        private final int height;
//
//        public pillarData(int x, int y, int z, int height) {
//            this.x = x;
//            this.y = y;
//            this.z = z;
//            this.height = height;
//            this
//        }
//
//        public int x() { return x; }
//        public int y() { return y; }
//        public int z() { return z; }
//        public int height() { return height; }
//        public int radius() { return radius; }
//
//
//        @Override
//        public String toString() {
//            return "pillarData{" +
//                    "x=" + x +
//                    ", y=" + y +
//                    ", z=" + z +
//                    ", height=" + height +
//                    ", radius=" + radius + "}";
//        }
//    }

    public static long Simulate(Random random, long seed, int inputgameticks) {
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
        return random.getSeed();
    }
}
