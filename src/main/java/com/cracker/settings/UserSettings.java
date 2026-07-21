package com.cracker.settings;

import java.util.Map;

import com.cracker.minecraft.ChunkPos;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.minecraft.MobType;
import com.cracker.util.Vec3i;

public record UserSettings(
		
	    MinecraftVersion version,
	    String designName,
	    
	    boolean forceWidth,
	    boolean mobSpawning,
	    
	    Map<MobType,Boolean> switches,
	    
	    ChunkPos controlChunk,
	    
	    Vec3i bedrockPos,
	    
	    int instantLineCalls,
	    int renderDistance,
	    int numPlayers,
	    int defaultGameticks,
	    int endstoneHeight,
	    int pillarWidth
	    
		) {}