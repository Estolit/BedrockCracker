package com.cracker;

import com.cracker.Cracker.pillarData;
import com.seedfinding.latticg.util.Rand;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Simulation {

    public static int advanceTimes;
	public static int gametickDelay;
	public static long targetSeed;

	public static final int limit = 255;
	private static int RD() { return Settings.renderDistance; } 
	private static int playersSize() { return Settings.numPlayers; } 
	private static int loadedChunks() { int rd = Settings.renderDistance; return (1 + rd * 2) * (1 + rd * 2); } 
	private static int playerChunkX() { return Settings.playerChunk[0]; } 
	private static int playerChunkZ() { return Settings.playerChunk[1]; } 
	private static String version() { return Settings.gameVersion; } 
	private static String machine() { return Settings.design; } 
	private static List<String> switches() { return Settings.mobSwitches; }
	
	private static final Map<String, Integer> MachineCalls = Map.of(
		    "standard", 1,
		    "kobra", 22,
		    "flying machine", 1,
		    "custom", 0
		);

    public static void simulate(Rand random, int inputGameticks, pillarData pillar) {
        
        // Cracked seed at this point is the exact seed before the hoppers made their calls, so we simulate them.
    	
        for (int hopper = 0; hopper < 16; hopper++) {
            random.nextInt(16);
        }
        
        // Then we simulate the rest of the gametick.
        
        //getConnectionSim(random); Does nothing.
        playerManagerSim(random);
        //saveWorlds(random); Does nothing either.
        
        // Now we find the desired seed.
        
        simulateGametick(random, inputGameticks);
        
        Rand randAlgorithm = Rand.copyOf(random); // We save the seed for the algorithm.
        
        boolean found = findTarget(random, pillar);
        
        // If the seed is too far away from the one we would have after accounting for the gametick interval, we can add delay to it. We use the following algorithm.
        
        int delay = 0;
        
        while (delay < 6000 - inputGameticks & !found) {
        	
    		delay++;
    		
    		gametickDelay = delay;

        	simulateGametick(randAlgorithm, 1);
        	
        	Rand helperAlgorithm = Rand.copyOf(randAlgorithm);
        	
        	found = findTarget(randAlgorithm, pillar);
        	
        	randAlgorithm.setInternalSeed(helperAlgorithm.getSeed());
        	
        }
        
        System.out.println("Delay: " + gametickDelay);

    }
    
    private static boolean findTarget(Rand random, pillarData pillar) {
    	
    	// Given every contraption in every version will make use of a piston in order to obtain the bedrock item, we need to simulate the final gametick up to the block event phase.
    	
        tickWeatherSim(random);
        //biomeSourceSim(random);
        //wakeSleepingPlayersSim(random);
        //timeOfDaySim(random);
        mobSpawningSim(random);
        //chunkSourceSim(random);
        //calculateAmbientDarknessSim(random);
        doScheduledTicksSim(random);
        tickChunksSim(random);
        //chunkMapSim(random);
        villagesSim(random);
        villageSiegeSim(random);
        //portalForcerSim(random);
        
        // Then comes the block event phase.
        
        simulateMachine(random); // This accounts for the calls pistons make before and including the last one, the one that moves/breaks the bedrock, in the final gametick.
        
        Rand helperTargeting = Rand.copyOf(random);
        long target = 0L;
        
        for (int advance = 0; advance < limit; advance++) { // This loop tests every seed after the one provided and finds the first one than would generate the pillar in the desired configuration.
            
            random.setInternalSeed(helperTargeting.getSeed());
            target = random.getSeed();
            
            simulatePopulation(random); // Simulates ore generation.
            
            if (random.nextInt(5) == 0  // Pillar generates.
                && random.nextInt(16) == pillar.x() // Pillar x coordinate coincides.
                && random.nextInt(16) == pillar.z() // Pillar z coordinate coincides.
                && random.nextInt(32) == pillar.height()) { // Pillar height coincides.
                
                if (!pillar.forceWidth() || random.nextInt(4) == pillar.width()) { // Either pillar width isn't considered or it coincides.
                    advanceTimes = advance;
                    targetSeed = target;
                    System.out.println("targetSeed: " + target);
                    return true;
                }
            }
            helperTargeting.advance(1);
        }
        return false;
    }
    
    private static void simulateGametick(Rand random, int gametickInterval) {
    	
        for (int gametick = 0; gametick < gametickInterval; gametick++) {
            
            // Inside each gametick, we can simulate each phase. Commented phases NEVER make calls.
        	
            tickWeatherSim(random);
            //biomeSourceSim(random);
            //wakeSleepingPlayersSim(random);
            //timeOfDaySim(random);
            mobSpawningSim(random);
            //chunkSourceSim(random);
            //calculateAmbientDarknessSim(random);
            doScheduledTicksSim(random);
            tickChunksSim(random);
            //chunkMapSim(random);
            villagesSim(random);
            villageSiegeSim(random);
            //portalForcerSim(random);
            doBlockEventsSim(random);
            tickablesSim(random);
            tickEntitiesSim(random); // and block entities.
            //getConnectionSim(random);
            playerManagerSim(random);
            //saveWorlds(random);
        }
    }

    
    private static void tickWeatherSim(Rand random) {
    	// We leave this method blank as weather calculations do not make calls in the end dimension.
    }
    
    private static void mobSpawningSim(Rand random) {
    	
    	HashMap<Chunk, Boolean> mobSpawningChunks = new HashMap<>();

        for (int n = 0; n < playersSize(); ++n) {
	        
        	// We might change this so players can stay in different chunks (We are probably not doing that though).

            for (int dx = -8; dx <= 8; ++dx) {
                for (int dy = -8; dy <= 8; ++dy) {
                    boolean bl = dx == -8 || dx == 8 || dy == -8 || dy == 8;
                    Chunk object = new Chunk(dx + playerChunkX(), dy + playerChunkZ());
                    if (!bl) {
                        mobSpawningChunks.put(object, false);
                        continue;
                    }
                    if (mobSpawningChunks.containsKey(object)) continue;
                    mobSpawningChunks.put(object, true);
                }
            }
        }

        // for every mob switch that was not made loop
        for(int i = 0; i < 4 - switches().size(); i++) {
            // get mob spawning chunks
            for (Chunk chunk : mobSpawningChunks.keySet()) {
            	
            	if (((Boolean)mobSpawningChunks.get(chunk)).booleanValue()) continue;
            	
            	// From getRandomPosInChunk():

                int x = chunk.x * 16 + random.nextInt(16);
                int z = chunk.z * 16 + random.nextInt(16);
				int y = Heightmap.getHeight(x, z, chunk.x, chunk.z, 0, version(), random);

                // spawn logic continues here
            }
        }
    }
    
    private static void doScheduledTicksSim(Rand random) {
    	// We leave this method blank as no calls will be made.
    }
    
    private static void tickChunksSim(Rand random) { // From tickChunks() in ServerWorld.java

    	//super.tickChunks(); calls purgeTickingChunks() in World.java, that makes the following calls:
	
	    /* Ticking chunks are defined by players and their view distance.
	    for (n4 = 0; n4 < this.players.size(); ++n4) {
	        n = this.getChunkViewDistance();
	        for (int i = -n; i <= n; ++i) {
	            for (int j = -n; j <= n; ++j) {
	                this.tickingChunks.add(new ChunkPos(i + n3, j + n2));
	            }
	        }
	    }
	    */
	    // the loadedChunks variable is the same as the function above, just multiply by the number of players.
	        
	                
	    /*
	    if (this.ambientSoundCooldown > 0) { // We now know that the cooldown gets reduced by one unit each gametick.
	        --this.ambientSoundCooldown;
	    }
	    */
	    	
	    //this.profiler.push("playerCheckLight"); // playerCheckLight makes a defined set of nextInt() calls.
	    //if (!this.players.isEmpty()) {
	        random.nextInt(playersSize());
	
	        random.nextInt(11);
	        random.nextInt(11);
	        random.nextInt(11);
	        //this.checkLight(n3, n2, n);
	    //}
	            
	    for (int i = 0; i < loadedChunks() ; i++) {
	
	    	//tickAmbienceAndLight(n7, n8, worldChunk); makes the following calls:
	        
	        /* We can notice there is uncertainty when trying to account for moodSound calls. But we can avoid bothering if we operate in a 6000 gametick margin from the last cave sound.
	        this.profiler.swap("moodSound");
	        if (this.ambientSoundCooldown == 0 && !this.isMultiplayer) {
	            this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
	            int n = this.randomTickLCG >> 2;
	            int n2 = n & 0xF;
	            int n3 = n >> 8 & 0xF;
	            int n4 = n >> 16 & 0xFF;
	            Block block = chunk.getBlockAt(n2, n4, n3);
	            if (block.getMaterial() == Material.AIR && this.getActualLight(n2 += x, n4, n3 += z) <= this.random.nextInt(8) && this.getLight(LightType.SKY, n2, n4, n3) <= 0 && (playerEntity = this.getNearestPlayer((double)n2 + 0.5, (double)n4 + 0.5, (double)n3 + 0.5, 8.0)) != null && playerEntity.squaredDistanceTo((double)n2 + 0.5, (double)n4 + 0.5, (double)n3 + 0.5) > 4.0) {
	                this.playSound((double)n2 + 0.5, (double)n4 + 0.5, (double)n3 + 0.5, "ambient.cave.cave", 0.7f, 0.8f + this.random.nextFloat() * 0.2f);
	                this.ambientSoundCooldown = this.random.nextInt(12000) + 6000;
	            }
	        }
	        this.profiler.swap("checkLight");
	        chunk.checkBorderLight();
	        */
	    	
	        //this.profiler.swap("thunder"); // thunder makes a nextInt(1000) call every gametick even if not raining nor thundering.
	        if (random.nextInt(100000) == 0 // && this.isRaining() && this.isThundering()) {
	        ) { }
	
	        //this.profiler.swap("iceandsnow"); // iceandsnow makes a nextInt(16) call every gametick.
	        if (random.nextInt(16) == 0) { }
	
	        //this.profiler.swap("tickBlocks"); // If anyone ever tries to actually account for random tick calls, they have our deepest respect.
	        /*
	        for (WorldChunkSection worldChunkSection : worldChunk.getSections()) {
	            if (worldChunkSection == null || !worldChunkSection.hasRandomTickingBlocks()) continue;
	            for (int i = 0; i < 3; ++i) {
	                this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
	                int n9 = this.randomTickLCG >> 2;
	                int n10 = n9 & 0xF;
	                int n11 = n9 >> 8 & 0xF;
	                int n12 = n9 >> 16 & 0xF;
	                ++n2;
	                Block block = worldChunkSection.getBlock(n10, n12, n11);
	                if (!block.ticksRandomly()) continue;
	                ++n;
	                block.tick(this, n10 + n7, n12 + worldChunkSection.getOffsetY(), n11 + n8, this.random);
	            }
	        }
	        this.profiler.pop();
	        */
    	}
    }
    
    private static void villagesSim(Rand random) {
    	// We leave this method blank as no villages will attempt summoning iron golems in our setup.
    }
    
    private static void villageSiegeSim(Rand random) {
    	// We leave this method blank as no zombie will suffer damage in our setup.
    }
    
    private static void doBlockEventsSim(Rand random) {
    	// We leave this blank as piston calls are already being accounted for.
    }
    
    private static void tickablesSim(Rand random) {
    	// We leave this blank as there will not be randomtickable blocks that would make calls in our setup.
    }
    
    private static void tickEntitiesSim(Rand random) {
    	// We leave this blank as there will not be any entities in entity processing chunks in our setup.
    }
    
    private static void playerManagerSim(Rand random) {
    	// TODO ?
    }
    
    private static void simulateMachine(Rand random) {
        
    	int pistons = MachineCalls.getOrDefault(machine(), 0);

        for (int i = 0; i < pistons; i++) {
        	
            random.nextFloat(); // Piston playSound() call.
            
        }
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
    
    public static class Chunk {
        public final int x;
        public final int z;

        public Chunk(int x, int z) {
            this.x = x;
            this.z = z;
        }
    }

}