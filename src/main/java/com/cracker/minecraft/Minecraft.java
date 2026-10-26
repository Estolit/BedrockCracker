package com.cracker.minecraft;

import java.util.List;

public class Minecraft {
    
	public static final int CHUNK_SIDE_LENGTH = 16;
	public static final int POPULATION_AREA_SIDE_LENGTH = 16;
    public static final int POPULATION_AREA_OFFSET = 8;
    
    public static final int MAX_SPAWNING_CHUNK_DISTANCE = 7;
    public static final int PASSIVE_MOB_SPAWNING_INTERVAL = 400;
    public static final int PACKS_PER_MOBTYPE = 3;
    public static final int MOBS_PER_PACK = 4;
    
    public static final int PILLAR_CHANCE = 5;
    public static final int HEIGHT_VARIATION = 32;
    public static final int RADIUS_VARIATION = 4;
    public static final int BASE_PILLAR_HEIGHT = 6;
    
    public static final int OLD_TICKING_RANGE = 7;
    public static final int CHECK_LIGHT_CUBE_SIDE_LENGTH = 11;
    public static final int THUNDER_CHANCE = 100000;
    public static final int ICE_AND_SNOW_CHANCE = 16;
    
    public static final int VEIN_VERTICAL_OFFSET_RANGE = 3;
    
	public static final List<MinecraftVersion> AVAILABLE_VERSION_LIST = List.of(
			MinecraftVersion.V1_5,
			MinecraftVersion.V1_6,
			MinecraftVersion.V1_7_ONE,
			MinecraftVersion.V1_7_TWO,
			MinecraftVersion.V1_7_THREE,
			MinecraftVersion.V1_8
		); // TODO Relocate this list
}
