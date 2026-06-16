package com.cracker.settings;

import java.io.File;

import java.util.Map;

public class Settings {
	
	public record Vec3i(int x, int y, int z) {}
	
	public record UserSettings(
			
		    String version,
		    String design,
		    
		    boolean isMultiplayer,
		    boolean forceWidth,
		    boolean mobSpawning,
		    
		    Map<String,Boolean> switches,
		    
		    File schematicFile,
		    
		    Vec3i bedrockPos,
		    Vec3i controlPlayerPos,
		    Vec3i extraPlayerPos,
		    int instantLineCalls,
		    int renderDistance,
		    int numPlayers,
		    int defaultGameticks,
		    int endstoneHeight,
		    int pillarWidth
		    
			) {}

}
