package com.cracker.design;

import java.io.File;
import java.util.HashMap;
import java.util.List;

import com.cracker.minecraft.ChunkData;
import com.cracker.minecraft.ChunkPos;
import com.cracker.minecraft.MinecraftVersion;

public record Design(

	File file,

	String name,

	List<MinecraftVersion> compatibleVersions,

	int defaultDelay,
	int instantLineCalls,

	HashMap<ChunkPos, ChunkData> chunkMap

	) {

}
