package com.cracker;

import com.cracker.Cracker.pillarData;
import com.seedfinding.latticg.util.Rand;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class Simulation {

    public static int advanceTimes;
	public static int gametickDelay;
	public static long targetSeed;
    public static int initialTick;
	public static final int limit = 255;
	private static int playerChunkX;
    private static int playerChunkY;
	private static int playerChunkZ;
	private static int RD;
    private static boolean isMultiplayer;
    private static int playersSize;
    private static int loadedChunks;
    private static String version;
    private static String machine;
    private static int[] mainPlayerPos;
    private static int[] extraPlayerPos;
    private static List<String> switches;
    private static String jsonFile;
    private static final List<String> mobTypes = List.of("Hostile", "Passive", "Water", "Ambient");
	private static void initializeSettings() {
		playerChunkX = Settings.playerChunk[0];
        playerChunkY = Settings.playerChunk[1];
		playerChunkZ = Settings.playerChunk[2];
        initialTick = Settings.initialTick;
		RD = Settings.renderDistance;
        isMultiplayer = Settings.multiplayer;
		playersSize = Settings.numPlayers;
		loadedChunks = (1 + RD * 2) * (1 + RD * 2);
		version = Settings.gameVersion;
		machine = Settings.design;
		switches = Settings.mobSwitches;
		jsonFile = machine + "_" + version + ".json";
        mainPlayerPos = Designs.designs.stream()
                .filter(d -> d.get("name").equals(machine))
                .findFirst()
                .map(d -> (int[]) d.get("controllingPlayerCoords"))
                .orElseThrow(() -> new RuntimeException("Design not found: " + machine));
        System.out.println(Arrays.toString(mainPlayerPos));
        extraPlayerPos = Designs.designs.stream()
                .filter(d -> d.get("name").equals(machine))
                .findFirst()
                .map(d -> (int[]) d.get("extraPlayersCoords"))
                .orElseThrow(() -> new RuntimeException("Design not found: " + machine));
        System.out.println(Arrays.toString(extraPlayerPos));
	}


    public static void simulate(Rand random, int inputGameticks, pillarData pillar) {
        // Refresh settings from GUI each time simulate is called
        initializeSettings();
        System.out.println("All settings: "+ "playerChunkX: " + playerChunkX + ", "+ "playerChunkZ: " + playerChunkZ + ", "+ "RD: " + RD + ", "+ "playersSize: " + playersSize + ", "+ "loadedChunks: " + loadedChunks + ", "+ "version: " + version + ", "+ "machine: " + machine + ", "+ "switches: " + switches + ", "+ "jsonFile: " + jsonFile + ", "+ "Arrays.toString(mainPlayerPos): " + Arrays.toString(mainPlayerPos) + ", "+ "Arrays.toString(extraPlayerPos): " + Arrays.toString(extraPlayerPos) + ", "+ "initialTick);: " + initialTick);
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
        JSONObject chunksJson;  // global or in method scope

        try (FileReader reader = new FileReader(jsonFile)) {
            JSONParser parser = new JSONParser();
            JSONObject root = (JSONObject) parser.parse(reader);
            chunksJson = (JSONObject) root.get("chunks"); // top-level "chunks" object
        } catch (IOException | ParseException e) {
            throw new RuntimeException("Failed to load chunk JSON", e);
        }

        // for every mob switch that was not made loop
        for(int i = 0; i < mobTypes.size() - (switches != null ? switches.size() : 0); i++) {
            // passive mobs spawn on a % 400 timer synced to total world time
            if (mobTypes.get(i).equals("Passive") && (switches == null || !switches.contains("Passive"))) {
                if (initialTick + gametickDelay % 400L == 0L) {
                    continue;
                }
            }
            // get mob spawning chunks
            for (int dx = -7; dx <= 7; ++dx) {
                for (int dz = -7; dz <= 7; ++dz) {


//                    random.nextFloat();
//                     random.setSeedScrambled(123456789L); // test
//                     System.out.println(random.nextInt(128)); // test

                    int chunkX = playerChunkX + dx;
                    int chunkZ = playerChunkZ + dz;

                    int x = chunkX * 16 + random.nextInt(16);
                    int z = chunkZ * 16 + random.nextInt(16);

                    int lx = x & 15;
                    int lz = z & 15;

                int x = chunk.x * 16 + random.nextInt(16);
                int z = chunk.z * 16 + random.nextInt(16);
				int y = Heightmap.getHeight(x, z, chunk.x, chunk.z, 0, version(), random);

                    int y; // version-dependent

                    if (chunkObj == null) {
                        y = random.nextInt(254);
                    } else if (version.equals("1.8")) {
                        JSONObject heightmap = (JSONObject) chunkObj.get("heightmap");
                        Long hmY = (heightmap != null) ? (Long) heightmap.get(lx + "," + lz) : null;
                        int surfaceY = (hmY != null) ? hmY.intValue() : 0;

                        int sectionBase = ((Long) chunkObj.getOrDefault("sectionBase", 0L)).intValue();
                        int k = Cracker.roundUpToMultiple(surfaceY + 1, 16);
//                         System.out.println("k is: " + k); // test
                        int bound = (k > 0) ? k : (sectionBase + 16 - 1);

                        y = random.nextInt(bound);

                    } else { // 1.7
//                         System.out.println("version is" + version); // test
                        int highestSectionTop = ((Long) chunkObj.get("highestSectionTop")).intValue();
                        int bound = highestSectionTop + 16 - 1;
                        y = random.nextInt(bound);
                    }
                    y += playerChunkY * 16;
                    // blockpos x y z
//                     System.out.println("rand pos at: " + x + ", " + y + ", " + z + " in chunk " + chunkX + ", " + chunkZ); // test

                    // spawn logic continues here

                    for(int j = 0; j < 3; ++j) {
                        int l2 = x;
                        int i3 = y;
                        int j3 = z;
                        for (int k3 = 0; k3 < 4; ++k3) {
                            l2 += random.nextInt(6) - random.nextInt(6);
                            i3 += random.nextInt(1) - random.nextInt(1);
                            j3 += random.nextInt(6) - random.nextInt(6);
                            // Check spawn conditions here if needed
                            float f = (float)l2 + 0.5F;
                            float f1 = (float)j3 + 0.5F;

                            double range = 24.0D;
                            boolean playerInRange = false;

                            for(int ps = 0; ps < (isMultiplayer ? 2 : 1); ++ps) {
                                var plPos = ps == 0 ? mainPlayerPos : extraPlayerPos;
                                double d0 = plPos[0] - f;
                                double d1 = plPos[1] - i3;
                                double d2 = plPos[2] - f1;
                                double theBigD = d0 * d0 + d1 * d1 + d2 * d2;
                                if (theBigD < range * range) {
                                    playerInRange = true;
                                    break;
                                }
                            }
                            if(!playerInRange) {continue;}

                            /*
                            public double getDistanceSq(double x, double y, double z) {
                                double d0 = this.posX - x;
                                double d1 = this.posY - y;
                                double d2 = this.posZ - z;
                                return d0 * d0 + d1 * d1 + d2 * d2;
                            }
                            */

                            /*
                            public boolean isAnyPlayerWithinRangeAt(double x, double y, double z, double range) {
                                for(int i = 0; i < this.playerEntities.size(); ++i) {
                                    EntityPlayer entityplayer = (EntityPlayer)this.playerEntities.get(i);
                                    if(EntitySelectors.NOT_SPECTATING.apply(entityplayer)) {
                                        double d0 = entityplayer.getDistanceSq(x, y, z);
                                        if(range < 0.0D || d0 < range * range) {
                                            return true;
                                        }
                                    }
                                }

                                return false;
                            }
                            */

                            // THIS IS IMPORTANT:
                            /*
                            if(!worldServer.isAnyPlayerWithinRangeAt((double)f, (double)i3, (double)f1, 24.0D))
                             */
                            // next int 10 needs to be whenever the current mob type is hostile
                            if (mobTypes.get(i).equals("Hostile") && (switches == null || !switches.contains("Hostile"))) {
                                random.nextInt(10);
                            }

                            // next float if a mob spawns, but then you have larger problems
                        }
                    }
                }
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
	        random.nextInt(playersSize);

	        random.nextInt(11);
	        random.nextInt(11);
	        random.nextInt(11);
	        //this.checkLight(n3, n2, n);
	    //}

	    for (int i = 0; i < loadedChunks ; i++) {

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

    private static void simulateMachine(Rand random) {
        // TODO ?
        // move to Designs.java
        if (machine.equals("standard")) {
            // Account for machine-specific calls here.
            int nonLineChunks = 2; // chunks that have instant line excluding the control chunk and 2 breaking chunks   
            // control panel calls
            
            // redstone line calls per chunk
            for (int i = 0; i < (RD - nonLineChunks /*chunks that have instant line excluding the control chunk and 2 breaking chunks */); i++) {
                //piston retract calls
                random.nextFloat();
            }
            
            // chunk load calls

            // breaker calls
            if (version.equals("1.8")) {
                // 1.8 has slime so different calls

            } else {
                // other versions without slime

            }

        } else if (machine.equals("kobra")) {
            // Account for machine-specific calls here.
            int nonLineChunks = 5; // chunks that have instant line excluding the control chunk and the kobra itself
            // control panel calls

            // infinity line calls per chunk
            for (int i = 0; i < (RD - nonLineChunks /*chunks that have instant line excluding the control chunk and the kobra itself */); i++) {
                //infinity line calls
                //todo
                random.nextFloat();
                random.nextFloat();
            }

            // chunk load calls

            // kobra calls
            // for pistons in kobra?
        } else if (machine.equals("flying machine")) {
            // Account for machine-specific calls here.
            int nonLineChunks = 4; // chunks that have instant line excluding the control chunk and the flying machine itself
            // control panel calls

            // flying machine line calls per chunk
            for (int i = 0; i < (RD - nonLineChunks /*chunks that have instant line excluding the control chunk and the flying machine itself */); i++) {
                //flying machine line calls
                //todo
                
            }

            // chunk load calls

            // flying machine calls

        } else if (machine.equals("custom")) {
            // Account for machine-specific calls here.
            int nonLineChunks = 0; // TODO: Set to the number of chunks that do not have custom machine lines.
            // control panel calls
            // System.out.println("Custom machine simulation not yet implemented.");
            // custom machine trigger line calls per chunk
            for (int i = 0; i < (RD - nonLineChunks /*the custom chunk exclusions */); i++) {
                //custom machine line calls
                //todo
                
            }

            // chunk load calls

            // custom machine calls

        }
    }

}