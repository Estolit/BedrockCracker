package com.cracker.manipulation;

import com.cracker.design.Design;
import com.cracker.design.Design.Chunk;
import com.cracker.design.Design.DesignEntry;
import com.cracker.settings.Settings.UserSettings;
import com.cracker.settings.Settings.Vec3i;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class Simulation {
	
    private static final int ADVANCE_LIMIT = 255;
    private static final int GAMETICK_LIMIT = 6000;
    
    private static final int PILLAR_CHANCE = 5;
    private static final int POPULATION_AREA_SIDE_LENGTH = 16;
    private static final int HEIGHT_VARIATION = 32;
    private static final int RADIUS_VARIATION = 4;
    
    private static final int POPULATION_AREA_OFFSET = 8;
    private static final int BASE_PILLAR_HEIGHT = 6;
    
    private static final int CHECK_LIGHT_CUBE_SIDE_LENGTH = 11;
    private static final int THUNDER_CHANCE = 100000;
    private static final int ICE_AND_SNOW_CHANCE = 16;
    
    private static final int VEIN_VERTICAL_OFFSET_RANGE = 3;
    
    private static final int PASSIVE_MOB_SPAWNING_INTERVAL = 400;
    private static final int CHUNK_SIDE_LENGTH = 16;
    private static final int SPAWNING_PROHIBITED_RADIUS = 24;
    private static final int MAX_SPAWNING_CHUNK_DISTANCE = 7;
    
    private static final OreConfig OLD_DIRT = new OreConfig(33, 20, 0, 256);
    private static final OreConfig OLD_GRAVEL = new OreConfig(33, 10, 0, 256);
    private static final OreConfig NEW_DIRT = new OreConfig(33, 10, 0, 256);
    private static final OreConfig NEW_GRAVEL = new OreConfig(33, 8, 0, 256);
    private static final OreConfig GRANITE = new OreConfig(33, 10, 0, 80);
    private static final OreConfig DIORITE = new OreConfig(33, 10, 0, 80);
    private static final OreConfig ANDESITE = new OreConfig(33, 10, 0, 80);
    private static final OreConfig COAL = new OreConfig(17, 20, 0, 128);
    private static final OreConfig IRON = new OreConfig(9, 20, 0, 64);
    private static final OreConfig GOLD = new OreConfig(9, 2, 0, 32);
    private static final OreConfig REDSTONE = new OreConfig(8, 8, 0, 16);
    private static final OreConfig DIAMOND = new OreConfig(8, 1, 0, 16);
    private static final OreConfig LAPIS = new OreConfig(7, 1, 0, 16);

    private int advanceTimes;
    private int gametickDelay;
    private long targetSeed;
    
    public int getAdvanceTimes() { return advanceTimes; }
    public int getGametickDelay() { return gametickDelay; }
    public long getTargetSeed() { return targetSeed; }
    
    private LogRandom random;

    private final String version;
    private final String design;
    private final boolean isMultiplayer;
    private final boolean forceWidth;
    private final boolean mobSpawning;
    private final Map<String,Boolean> switches;
    private final File schematicFile;
    private final Vec3i bedrockPos;
    private final Vec3i controlPlayerPos;
    private final Vec3i extraPlayerPos;
    private final int renderDistance;
    private final int numPlayers;
    private final int defaultGameticks;
    private final int endstoneHeight;
    private final int pillarWidth;
    
    private final long reversedSeed;
    
    private final String[] mobTypes = {"Hostile", "Passive", "Water", "Ambient"};
    
    private final PopulationGoal goal;
    
    private final Design designData;
    
    /*
     * Settings initialization.
     * 
     * The Simulation contains different internal objects that may be used along the attempt.
     * Those are the settings previously generated from the user interface.
     */

    public Simulation(UserSettings settings, Reversal reversal) {
        
        this.version = settings.version();
        this.design = settings.design();
        this.isMultiplayer = settings.isMultiplayer();
        this.forceWidth = settings.forceWidth();
        this.mobSpawning = settings.mobSpawning();
        this.switches = settings.switches();
        this.schematicFile = settings.schematicFile();
        this.bedrockPos = settings.bedrockPos();
        this.renderDistance = settings.renderDistance();
        this.numPlayers = settings.numPlayers();
        this.defaultGameticks = settings.defaultGameticks();
        this.endstoneHeight = settings.endstoneHeight();
        this.pillarWidth = settings.pillarWidth();
        
        DesignEntry designEntry = Design.designs.stream()
                .filter(d -> design.equals(d.name()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Design not found: " + design));
        
        this.controlPlayerPos = settings.controlPlayerPos() != null ? settings.controlPlayerPos() : designEntry.controlPlayerPos();
        this.extraPlayerPos = settings.extraPlayerPos() != null ? settings.extraPlayerPos() : designEntry.extraPlayerPos();
        
        this.reversedSeed = reversal.getReversedSeed();
        
        this.designData = mobSpawning ? new Design(design, version, schematicFile) : null;
        
        this.goal = obtainPopulationGoal();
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
		
		int chunkPosX = posX & (CHUNK_SIDE_LENGTH - 1);
		int chunkPosZ = posZ & (CHUNK_SIDE_LENGTH - 1);
    	
		int populationPosX = (chunkPosX + POPULATION_AREA_OFFSET) & (CHUNK_SIDE_LENGTH - 1);
		int populationPosZ = (chunkPosZ + POPULATION_AREA_OFFSET) & (CHUNK_SIDE_LENGTH - 1);
		
    	int extraHeight = (bedrockPos.y() - 1) - endstoneHeight - BASE_PILLAR_HEIGHT;
    	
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
    
    public void simulate() throws IOException {
    	
    	random = new LogRandom(reversedSeed, false);

        for (int hopper = 0; hopper < Reversal.HOPPERS; hopper++) {
            random.nextInt(Reversal.INVENTORIES_ABOVE_HOPPER);
        }
        
        playerManagerSim();
        
        simulateGametick(defaultGameticks);
        
        boolean found = findTarget();
        
        while (!found && gametickDelay++ < GAMETICK_LIMIT - defaultGameticks) {
        	
        	simulateGametick(1);
    		
        	found = findTarget();
        }
        
        if (!found) {
        	throw new RuntimeException("Failed attempt. Do not proceed.");
        }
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
    
    private boolean findTarget() throws IOException {
    	
    	long backup = random.getSeed();
    	
        tickWeatherSim();
        mobSpawningSim();
        doScheduledTicksSim();
        tickChunksSim();
        villagesSim();
        villageSiegeSim();
        
        LogRandom helper = random.copy();
        
        for (int advance = 0; advance < ADVANCE_LIMIT; advance++) {
        	
            random = helper.copy();
            
            simulateMachine(); 
            
            simulatePopulation();
            
            targetSeed = random.getSeed();
            
            if (random.nextInt(PILLAR_CHANCE) == 0 
                && random.nextInt(POPULATION_AREA_SIDE_LENGTH) == goal.x()
                && random.nextInt(POPULATION_AREA_SIDE_LENGTH) == goal.z()
                && random.nextInt(HEIGHT_VARIATION) == goal.height()
                && (!forceWidth || random.nextInt(RADIUS_VARIATION) == goal.radius())) {
                	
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
        
        for(String type : mobTypes) {
        	
        	if (switches.get(type)) { continue; }
        	
            if (type.equals("Passive") && (defaultGameticks + gametickDelay) % PASSIVE_MOB_SPAWNING_INTERVAL != 0) { continue; }
            
            int spawningAreaRadius = Math.min(renderDistance, MAX_SPAWNING_CHUNK_DISTANCE);
            
            for (int dx = -spawningAreaRadius; dx <= spawningAreaRadius; dx++) {
                for (int dz = -spawningAreaRadius; dz <= spawningAreaRadius; dz++) {

                    int chunkX = controlPlayerPos.x()/CHUNK_SIDE_LENGTH + dx;
                    int chunkZ = controlPlayerPos.z()/CHUNK_SIDE_LENGTH + dz;

                    int x = chunkX * CHUNK_SIDE_LENGTH + random.nextInt(CHUNK_SIDE_LENGTH);
                    int z = chunkZ * CHUNK_SIDE_LENGTH + random.nextInt(CHUNK_SIDE_LENGTH);

                    int lx = x & (CHUNK_SIDE_LENGTH - 1);
                    int lz = z & (CHUNK_SIDE_LENGTH - 1);

                    int y;
                    
                    Chunk chunk = designData.loadChunk(chunkX, chunkZ);

                    if (chunk.isVoid) {
                    	
                        y = random.nextInt(254);
                        
                    } else if (version.equals("1.8")) {

                        int height = chunk.getHeightAt(lx, lz);
                        
                        int sectionBase = chunk.sectionBase;
                        
                        int k = (height + 1) % 16 == 0 ? height + 1 : height + 1 + 16 - (height + 1) % 16;
                        
                        int bound = (k > 0) ? k : (sectionBase + 16 - 1);

                        y = random.nextInt(bound);

                    } else {
                    	
                    	int highestSectionTop = chunk.sectionBase;
                    	
                        int bound = highestSectionTop + 16 - 1;
                        y = random.nextInt(bound);
                        
                    }
                    
                    y += (controlPlayerPos.y() + 15) & ~15;

                    for(int j = 0; j < 3; ++j) {
                        int l2 = x;
                        int i3 = y;
                        int j3 = z;
                        for (int k3 = 0; k3 < 4; ++k3) {
                            l2 += random.nextInt(6) - random.nextInt(6);
                            i3 += random.nextInt(1) - random.nextInt(1);
                            j3 += random.nextInt(6) - random.nextInt(6);
                            
                            float f = (float)l2 + 0.5F;
                            float f1 = (float)j3 + 0.5F;
                            
                            boolean playerInRange = false;

                            for(int ps = 0; ps < (isMultiplayer ? 2 : 1); ++ps) {
                                var plPos = ps == 0 ? controlPlayerPos : extraPlayerPos;
                                double d0 = plPos.x() - f;
                                double d1 = plPos.y() - i3;
                                double d2 = plPos.z() - f1;

                                if (d0 * d0 + d1 * d1 + d2 * d2 < SPAWNING_PROHIBITED_RADIUS * SPAWNING_PROHIBITED_RADIUS) {
                                    playerInRange = true;
                                    break;
                                }
                            }
                            if(!playerInRange) {continue;}
                            
                            if (type.equals("Hostile")) {
                                random.nextInt(10);
                            }

                            // next float if a mob spawns, but then you have larger problems
                        }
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
    	
        random.nextInt(numPlayers);

        random.nextInt(CHECK_LIGHT_CUBE_SIDE_LENGTH);
        random.nextInt(CHECK_LIGHT_CUBE_SIDE_LENGTH);
        random.nextInt(CHECK_LIGHT_CUBE_SIDE_LENGTH);

	    for (int i = 0; i < (1 + renderDistance * 2) * (1 + renderDistance * 2) ; i++) {
	    	
	        random.nextInt(THUNDER_CHANCE);
	        
	        random.nextInt(ICE_AND_SNOW_CHANCE);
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
     * // TODO THE WHOLE METHOD AND ITS COMMENT
     */
    
    private void simulateMachine() {
        
    	int pistons = 22; 

        for (int i = 0; i < pistons; i++) {
        	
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
    
    private record OreConfig(int size, int count, int minHeight, int maxHeight) {}

    private void simulatePopulation() {
    	
        if (version.equals("1.8")) {

	        oreGen(NEW_DIRT);
	        oreGen(NEW_GRAVEL);
	        oreGen(GRANITE);
	        oreGen(DIORITE);		
	        oreGen(ANDESITE);
	    	oreGen(COAL);
	    	oreGen(IRON);
	    	oreGen(GOLD);
	    	oreGen(REDSTONE);
	    	oreGen(DIAMOND);
	    	lapisGen(LAPIS);
	    	
        } else {
        	
	        oreGen(OLD_DIRT);
	        oreGen(OLD_GRAVEL);
	    	oreGen(COAL);
	    	oreGen(IRON);
	    	oreGen(GOLD);
	    	oreGen(REDSTONE);
	    	oreGen(DIAMOND);
	    	lapisGen(LAPIS);
        }
    }
    
    private void oreGen(OreConfig ore) {

        for (int i = 0; i < ore.count(); i++) {

            random.nextInt(POPULATION_AREA_SIDE_LENGTH);
            random.nextInt(ore.maxHeight() - ore.minHeight());
            random.nextInt(POPULATION_AREA_SIDE_LENGTH);
            random.nextFloat();
            random.nextInt(VEIN_VERTICAL_OFFSET_RANGE);
            random.nextInt(VEIN_VERTICAL_OFFSET_RANGE);

            for (int l = 0; l < ore.size(); ++l) {
                random.nextDouble();
            }
        }
    }
    
    private void lapisGen(OreConfig ore) {

        for (int i = 0; i < ore.count(); i++) {
        	
        	random.nextInt(POPULATION_AREA_SIDE_LENGTH);
            random.nextInt(ore.maxHeight());
            random.nextInt(ore.maxHeight());
            random.nextInt(POPULATION_AREA_SIDE_LENGTH);
            random.nextFloat();
            random.nextInt(VEIN_VERTICAL_OFFSET_RANGE);
            random.nextInt(VEIN_VERTICAL_OFFSET_RANGE);

            for (int l = 0; l < ore.size(); ++l) {
                random.nextDouble();
            }
        }
    }
    
    public void log() throws IOException {
    	
    	random = new LogRandom(reversedSeed, true);

        for (int hopper = 0; hopper < Reversal.HOPPERS; hopper++) {
            random.nextInt(Reversal.INVENTORIES_ABOVE_HOPPER);
        }
        
        playerManagerSim();
        
        simulateGametick(defaultGameticks + gametickDelay);
    	
        tickWeatherSim();
        mobSpawningSim();
        doScheduledTicksSim();
        tickChunksSim();
        villagesSim();
        villageSiegeSim();
        
        for (int advance = 0; advance < advanceTimes; advance++) { random.nextFloat(); }
        
        simulateMachine(); 
        
        simulatePopulation();
        
        random.nextInt(PILLAR_CHANCE);
        random.nextInt(POPULATION_AREA_SIDE_LENGTH);
        random.nextInt(POPULATION_AREA_SIDE_LENGTH);
        random.nextInt(HEIGHT_VARIATION);	
        if (forceWidth) { random.nextInt(RADIUS_VARIATION); }
        
        random.close();
        
    }
}