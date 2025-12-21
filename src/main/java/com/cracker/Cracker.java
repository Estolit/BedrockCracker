package com.cracker;

import java.util.List;

import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;

public class Cracker {
	
	public static void run(List<Integer> readings, int gameticks, pillarData pData) {
		long crackedSeed = crackSeed(readings);
		
		pillarData pillar = validData(pData);
		
        Random random = new Random();
        random.setSeed(crackedSeed);
        
        Simulation.simulate(random, gameticks, pillar);
        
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
    
    public static pillarData validData(pillarData pData) {
    	int chunkX;
    	int chunkZ;
    	if (pData.x >= 0) { chunkX = pData.x % 16; } else { chunkX = 15 + (pData.x % -16); }
    	if (pData.z >= 0) { chunkZ = pData.z % 16; } else { chunkZ = 15 + (pData.z % -16); }
    	int randXoffset = chunkX;
    	int randZoffset = chunkZ;
    	if (chunkX > 7) { randXoffset += -8; } else { randXoffset += 8; }
    	if (chunkZ > 7) { randZoffset += -8; } else { randZoffset += 8; }
    	int randHeight = pData.height - 7;
    	int randRadius = (pData.width - 1) / 2 - 1;
    	pillarData updated = new pillarData(randXoffset, randZoffset, randHeight, randRadius, pData.forceWidth);
    	return updated;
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