package com.cracker.settings;

import java.util.Map;

import com.cracker.minecraft.ChunkPos;
import com.cracker.minecraft.MobType;

public record MobSpawningSettings(
		
	boolean mobSpawning,
	
    Map<MobType,Boolean> switches,

    ChunkPos controlChunkPos

) {

}
