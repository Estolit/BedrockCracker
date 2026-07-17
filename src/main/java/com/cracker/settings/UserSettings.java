package com.cracker.settings;

import java.util.Map;

import com.cracker.util.ChunkPos;
import com.cracker.util.Vec3i;

public record UserSettings(
		
	    String version,
	    String design,
	    
	    boolean forceWidth,
	    boolean mobSpawning,
	    
	    Map<String,Boolean> switches,
	    
	    ChunkPos controlChunk,
	    
	    Vec3i bedrockPos,
	    
	    int instantLineCalls,
	    int renderDistance,
	    int numPlayers,
	    int defaultGameticks,
	    int endstoneHeight,
	    int pillarWidth
	    
		) {}