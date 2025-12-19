package com.cracker;

import java.util.List;

import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;

public class Cracker {
	
	public static void run(List<Integer> readings, int gameticks, pillarData pData) {
		long crackedSeed = crackSeed(readings);
		
        Random random = new Random();
        random.setSeed(crackedSeed);
        
        Simulation.simulate(random, gameticks, pData);
        
        long targetSeed = random.getSeed();
        System.out.println("Cracked: 0x" + Long.toHexString(crackedSeed) + ", target: 0x" + Long.toHexString(targetSeed)); // Delete eventually
        
        // We can now use Simulation.advanceTimes to know how many calls and which ones to make in our world
	}

    public static long crackSeed(List<Integer> readings) {
    	
        DynamicProgram dp = DynamicProgram.create(LCG.JAVA);
        
        for (int reading : readings) {
            dp.add(JavaCalls.nextInt(16).equalTo(reading));
        }
        return dp.reverse().findFirst().orElseThrow(() -> new RuntimeException("No seed found"));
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