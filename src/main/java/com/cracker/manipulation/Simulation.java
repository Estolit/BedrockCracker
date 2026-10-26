package com.cracker.manipulation;

import com.cracker.minecraft.ChunkData;
import com.cracker.minecraft.ChunkPos;
import com.cracker.design.Design;
import com.cracker.exception.AppException;
import com.cracker.settings.Settings;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.OperationKey;
import com.cracker.util.Vec3i;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.minecraft.MobType;
import com.cracker.minecraft.Ore;

import com.seedfinding.latticg.util.Rand;

import java.util.HashMap;
import java.util.Map;

public class Simulation {
	
    private static final int ADVANCE_LIMIT = 255;
    private static final int GAMETICK_LIMIT = 6000;
    
    private Rand random;

    private int advanceTimes;
    private int gametickDelay;
    private long targetSeed;
    
    public int getAdvanceTimes() {
    	return advanceTimes;
    }
    
    public int getGametickDelay() {
    	return gametickDelay;
    }
    
    public long getTargetSeed() {
    	return targetSeed;
    }
    
    private final HashMap<ChunkPos, Boolean> mobSpawningChunks = new HashMap<ChunkPos, Boolean>();

    private final MinecraftVersion version;
    private final boolean forceWidth;
    private final boolean mobSpawning;
    private final Map<MobType,Boolean> switches;
    private final ChunkPos controlChunkPos;
    private final Vec3i bedrockPos;
    private final int instantLineCalls;
    private final int renderDistance;
    private final int playerNumber;
    private final int defaultDelay;
    private final int endstoneHeight;
    private final int pillarWidth;
    
    private final long reversedSeed;
    private final Design design;
    
    private final PopulationGoal goal;
    
    /*
     * Settings initialization.
     * 
     * The Simulation contains different internal objects that may be used along the attempt.
     * Those are the settings previously generated from the user interface.
     */

    public Simulation(Settings settings, Long reversedSeed, Design design) {
        
        version = settings.minecraftSettings().version();
        playerNumber = settings.minecraftSettings().playerNumber();
        renderDistance = settings.minecraftSettings().renderDistance();
        
        bedrockPos = settings.pillarSettings().bedrockPos();
        forceWidth = settings.pillarSettings().forceWidth();
        pillarWidth = settings.pillarSettings().pillarWidth();
        endstoneHeight = settings.pillarSettings().endstoneHeight();
        
        defaultDelay = settings.designSettings().defaultDelay();
        instantLineCalls = settings.designSettings().instantLineCalls();
        
        mobSpawning = settings.mobSpawningSettings().mobSpawning();
        switches = settings.mobSpawningSettings().switches();
        controlChunkPos = settings.mobSpawningSettings().controlChunkPos();
        
        this.reversedSeed = reversedSeed;
        this.design = design;
        
        goal = obtainPopulationGoal();
    }
    
    /*
     * Population goal.
     * 
     * The record below stores the values the simulation will be compared directly to the ones obtain through nextInt() calls to our Random object.
     * The method translates world x and z coordinates, previously entered by the user, into offsets inside the population area.
     * It also converts pillar height into the randomly selected extra height, for the same reason.
     * Lastly, pillar width allows for radius calculation, which the pillar creation algorithm actually uses.
     */
    
    private record PopulationGoal(int x, int z, int height, int radius) {}
    
	private PopulationGoal obtainPopulationGoal() {
		
		int posX = (bedrockPos.x() < 0) ? bedrockPos.x() - 1 : bedrockPos.x();
		int posZ = (bedrockPos.z() < 0) ? bedrockPos.z() - 1 : bedrockPos.z();
		
		int chunkPosX = posX & (Minecraft.CHUNK_SIDE_LENGTH - 1);
		int chunkPosZ = posZ & (Minecraft.CHUNK_SIDE_LENGTH - 1);
    	
		int populationPosX = (chunkPosX + Minecraft.POPULATION_AREA_OFFSET) & (Minecraft.CHUNK_SIDE_LENGTH - 1);
		int populationPosZ = (chunkPosZ + Minecraft.POPULATION_AREA_OFFSET) & (Minecraft.CHUNK_SIDE_LENGTH - 1);
		
    	int extraHeight = (bedrockPos.y() - 1) - endstoneHeight - Minecraft.BASE_PILLAR_HEIGHT;
    	
    	int pillarRadius = (pillarWidth - 1) / 2 - 1;
    	
    	return new PopulationGoal(populationPosX, populationPosZ, extraHeight, pillarRadius);
	}
	
	/*
	 * Attempt execution.
	 * 
	 * Once the settings and the population goal have been set, the simulation will try to find the optimal seed, the target seed.
	 * That target seed will be the nearest seed from the one at the moment previous to the End pillar generation.
	 * It starts by defining the random object for the first time. It uses Java's LCG and the seed reversed from the hopper readings.
	 * LattiCG will reverse the seed to the moment prior to the readings, so we need to consume them. The rest of the first gametick is also simulated.
	 * Every seed advancing happened in the gameticks in between measurement and pillar generation are accounted for.
	 * If the target seed requires more than ADVANCE_LIMIT advances to be reached, the search will fail. The limit is the maximum advancing that the setup allows for.
	 * If the target seed is not found, the program will account for an additional gametick, as if the setup had an increased delay to the default one.
	 * The loop continues upon failure until a near enough seed is found. The amount of delay gameticks is saved as a public value that will later be managed by the GUI.
	 * If no seed is found after 6000 gameticks in total, the attempt will fail, and there is no fix to it.
	 * The program will notify the user and it will be required to interrupt the setup default clock output to prevent chunk population.
	 * Additional information on potential failure and how to prevent it can be found here: --- PATH TO OUR TESTLIMIT DATA AND PLOTS --- TODO
	 */
    
    public void simulate() throws AppException {
    	
    	random = Rand.ofInternalSeed(Reversal.lcg, reversedSeed);

        for (int hopper = 0; hopper < Reversal.HOPPERS; hopper++) {
            random.nextInt(Reversal.INVENTORIES_ABOVE_HOPPER);
        }
        
        playerManagerSim();
        
        simulateGametick(defaultDelay);
        
        boolean found = findTarget();
        
        while (!found && gametickDelay++ < GAMETICK_LIMIT - defaultDelay) {
        	
        	simulateGametick(1);
    		
        	found = findTarget();
        }
        
        if (!found) throw new AppException(
        		OperationKey.SIMULATION,
        		ErrorKey.NO_SEED_FOUND
        	);
    }
    
    /*
     * Search for a target seed.
     * 
     * The method below will try to find a valid target seed. If it fails to find one, the random object will remain the same.
     * Given every contraption in every version will make use of a piston in order to obtain the bedrock item, it will simulate the final gametick up to the block event phase.
     * Deliberate advancing, in every setup, will happen in the block event phase too, right before the pistons involved in the population trigger.
     * Every advancing posterior to the deliberate one will need to be accounted for inside the loop, as the seed will vary.
     * In the block event phase, it will account for the advancing the pistons activated before the last one make, the one that moves/breaks the bedrock.
     * After that, population will have been triggered, and ore generation needs to be simulated.
     * Finally the loop will check if the seed at that moment would generate an End pillar in the desired configuration.
     * In that case the seed is saved as the target seed and the deliberate advancing needed is saved too, both as public values, for the GUI to handle later.
     * If the loop fails to find a close enough target seed the random object is set to the same as it was at the moment of calling this method.
     */
    
    private boolean findTarget() {
    	
    	long backup = random.getSeed();
    	
        tickWeatherSim();
        mobSpawningSim();
        doScheduledTicksSim();
        tickChunksSim();
        villagesSim();
        villageSiegeSim();
        
        Rand helper = Rand.copyOf(random);
        
        for (int advance = 0; advance < ADVANCE_LIMIT; advance++) {
        	
        	random = Rand.copyOf(helper);
            
            simulateMachine(); 
            
            simulatePopulation();
            
            targetSeed = random.getSeed();
            
            if (random.nextInt(Minecraft.PILLAR_CHANCE) == 0 
                && random.nextInt(Minecraft.POPULATION_AREA_SIDE_LENGTH) == goal.x()
                && random.nextInt(Minecraft.POPULATION_AREA_SIDE_LENGTH) == goal.z()
                && random.nextInt(Minecraft.HEIGHT_VARIATION) == goal.height()
                && (!forceWidth || random.nextInt(Minecraft.RADIUS_VARIATION) == goal.radius())) {
                	
                advanceTimes = advance;
                return true;
            }
            helper.advance(1);
        }
        
        random.setInternalSeed(backup);
        return false;
    }
    
    /*
     * Gametick simulation.
     * 
     * This method will simulate every seed advancing occurred inside a gametick, from start to end, in every phase.
     * It does so for a given amount of gameticks, gametickInterval.
     * Some of Minecraft gametick phases do not advance the world random object seed.
     * Many of other gametick phases do not either, as every setup is carefully prepared to minimize the complexity of the simulation.
     * Those methods are simply left empty and do nothing.
     * To find more information on the setup requirements please direct to: --- PATH TO THE TUTORIAL DOCUMENTATION --- TODO
     */
    
    private void simulateGametick(int gametickInterval) {
    	
        for (int gametick = 0; gametick < gametickInterval; gametick++) {
        	
            tickWeatherSim();
            mobSpawningSim();
            doScheduledTicksSim();
            tickChunksSim();
            villagesSim();
            villageSiegeSim();
            doBlockEventsSim();
            tickablesSim();
            tickEntitiesSim();
            playerManagerSim();
        }
    }


    private void tickWeatherSim( ) {}
    
    /*
     * Mob spawning simulation.
     * 
     * 
     */

    private void mobSpawningSim() {
    	
    	if (!mobSpawning) return;
    	
    	if (mobSpawningChunks.isEmpty()) {
            
            for (int dx = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE - 1; dx <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE + 1; dx++) {
                for (int dz = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE - 1; dz <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE + 1; dz++) {
                	
                    boolean border = dx == -8 || dx == 8 || dz == -8 || dz == 8; // Maybe forget about the border chunks? TODO
                    mobSpawningChunks.put(new ChunkPos(controlChunkPos.getX() + dx, controlChunkPos.getZ() + dz), border);
                }
            }
    	}
        
        for (MobType type : MobType.values()) {
        	
        	if (switches.get(type)) continue;
        	
            if (type == MobType.PASSIVE && (defaultDelay + gametickDelay) % Minecraft.PASSIVE_MOB_SPAWNING_INTERVAL != 0) continue; // TODO
            
            for (ChunkPos chunkPos : mobSpawningChunks.keySet()) {
            	
            	if (mobSpawningChunks.get(chunkPos)) continue;
            	
                int x = random.nextInt(Minecraft.CHUNK_SIDE_LENGTH);
                int y;
                int z = random.nextInt(Minecraft.CHUNK_SIDE_LENGTH);
                
                int dx = chunkPos.getX() - controlChunkPos.getX();
                int dz = chunkPos.getZ() - controlChunkPos.getZ();
                
                ChunkData chunkData = design.chunkMap().get(new ChunkPos(dx, dz));

                if (chunkData == null) {
                	
                    y = random.nextInt(Minecraft.CHUNK_SIDE_LENGTH - 1);
                    
                } else if (version.hasAdvancedHeightmap()) {

                    int height = chunkData.heightmap()[x][z];
                                           
                    int k = (height + 1) % 16 == 0 ? height + 1 : height + 1 + 16 - (height + 1) % 16;
                    
                    int bound = (k > 0) ? k : chunkData.sectionTop();

                    y = random.nextInt(bound);
                    
                    if (chunkData != null && chunkData.solidBlocks().contains(new Vec3i(x, y, z))) continue;

                } else {
                	
                    y = random.nextInt(chunkData.sectionTop());
                    
                    if (chunkData != null && chunkData.nonAirBlocks().contains(new Vec3i(x, y, z))) continue;
                }
                
                if (type == MobType.WATER) continue;

                for(int pack = 0; pack < Minecraft.PACKS_PER_MOBTYPE; ++pack) {
                    for (int mob = 0; mob < Minecraft.MOBS_PER_PACK; ++mob) {
                    	
                        random.nextInt(6);
                        random.nextInt(6);
                        random.nextInt(1);
                        random.nextInt(1);
                        random.nextInt(6);
                		random.nextInt(6);
                    }
                }
            }
        }
    }
    
    private void doScheduledTicksSim() {}
    
    /*
     * Player check light, thunder, ice and snow and random tick simulation.
     * 
     * This gametick phase has three objectives that demand randomness.
     * The first one is to select a random player in the world, and randomly chooses a near position were light will be checked and updated.
     * The second goal is to, with a very low chance, summon a lightning bolt. Even if it's not thundering, as in the End dimension, the call will still be consumed.
     * Similarly, the third one is to generate either a snow layer or an ice block, with a slim chance.
     * Additionally, this phase manages random ticks, but we do not include them as seed advancing can be easily prevented.
     */

    private void tickChunksSim() {
    	
        random.nextInt(playerNumber);

        random.nextInt(Minecraft.CHECK_LIGHT_CUBE_SIDE_LENGTH);
        random.nextInt(Minecraft.CHECK_LIGHT_CUBE_SIDE_LENGTH);
        random.nextInt(Minecraft.CHECK_LIGHT_CUBE_SIDE_LENGTH);
        
        int tickingRange = version.hasDynamicTickingRange() ? renderDistance : Minecraft.OLD_TICKING_RANGE;

	    for (int i = 0; i < (1 + tickingRange * 2) * (1 + tickingRange * 2) ; i++) {
	    	
	        random.nextInt(Minecraft.THUNDER_CHANCE);
	        
	        random.nextInt(Minecraft.ICE_AND_SNOW_CHANCE);
    	}
    }
    
    private void villagesSim() {}
    
    private void villageSiegeSim() {}
    
    private void doBlockEventsSim() {}
    
    private void tickablesSim() {}
    
    private void tickEntitiesSim() {}
    
    private void playerManagerSim() {}
    
    /*
     * Machine simulation.
     * 
     * // TODO ITS COMMENT
     */
    
    private void simulateMachine() {

        for (int i = 0; i < instantLineCalls; i++) {
        	
            random.nextFloat();
            
        }
    }
    
    /*
     * Population simulation.
     * 
     * Right before trying to generate an End pillar, the game performs a sequence of ore vein generation attempts.
     * Four different parameters determine the how much the seed will be advanced.
     * The value count is the number of vein generation attempts per type of ore the populating chunk will make.
     * minHeight is the minimum height were a vein can generate in the world, however, it's rather trivial, as it's always 0.
     * maxHeight on the other hand is the maximum height, and will vary between ores.
     * Finally, size will set the length of the vein path, the number of interpolation steps and the maximum thickness, in a rather elaborated algorithm.
     * A random position inside the population area and a random height between minHeight and maxHeight will be chosen.
     * Three different random values also play hand on the shape and size of the generated vein.
     * Lastly, in 1.8 dirt and gravel count values were shortened, and granite, diorite and andesite were added.
     */

    private void simulatePopulation() {
    	
        if (version.hasNewOres()) {

	        oreGen(Ore.NEW_DIRT);
	        oreGen(Ore.NEW_GRAVEL);
	        oreGen(Ore.GRANITE);
	        oreGen(Ore.DIORITE);		
	        oreGen(Ore.ANDESITE);
	    	oreGen(Ore.COAL);
	    	oreGen(Ore.IRON);
	    	oreGen(Ore.GOLD);
	    	oreGen(Ore.REDSTONE);
	    	oreGen(Ore.DIAMOND);
	    	lapisGen(Ore.LAPIS);
	    	
        } else {
        	
	        oreGen(Ore.OLD_DIRT);
	        oreGen(Ore.OLD_GRAVEL);
	    	oreGen(Ore.COAL);
	    	oreGen(Ore.IRON);
	    	oreGen(Ore.GOLD);
	    	oreGen(Ore.REDSTONE);
	    	oreGen(Ore.DIAMOND);
	    	lapisGen(Ore.LAPIS);
        }
    }
    
    private void oreGen(Ore ore) {

        for (int i = 0; i < ore.count(); i++) {

            random.nextInt(Minecraft.POPULATION_AREA_SIDE_LENGTH);
            random.nextInt(ore.maxHeight() - ore.minHeight());
            random.nextInt(Minecraft.POPULATION_AREA_SIDE_LENGTH);
            random.nextFloat();
            random.nextInt(Minecraft.VEIN_VERTICAL_OFFSET_RANGE);
            random.nextInt(Minecraft.VEIN_VERTICAL_OFFSET_RANGE);

            for (int l = 0; l < ore.size(); ++l) {
                random.nextDouble();
            }
        }
    }
    
    private void lapisGen(Ore ore) {

        for (int i = 0; i < ore.count(); i++) {
        	
        	random.nextInt(Minecraft.POPULATION_AREA_SIDE_LENGTH);
            random.nextInt(ore.maxHeight());
            random.nextInt(ore.maxHeight());
            random.nextInt(Minecraft.POPULATION_AREA_SIDE_LENGTH);
            random.nextFloat();
            random.nextInt(Minecraft.VEIN_VERTICAL_OFFSET_RANGE);
            random.nextInt(Minecraft.VEIN_VERTICAL_OFFSET_RANGE);

            for (int l = 0; l < ore.size(); ++l) {
                random.nextDouble();
            }
        }
    }
}