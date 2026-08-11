package com.cracker.design;

import java.util.HashMap;
import java.util.List;

import com.cracker.minecraft.ChunkData;
import com.cracker.minecraft.ChunkPos;
import com.cracker.minecraft.MinecraftVersion;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

public record Design(

	String name,

	List<MinecraftVersion> compatibleVersions,

	int defaultDelay,
	int instantLineCalls,

	@JsonSerialize(keyUsing = ChunkPos.KeySerializer.class)
	@JsonDeserialize(keyUsing = ChunkPos.KeyDeserializer.class)
	HashMap<ChunkPos, ChunkData> chunkMap

	) {

}
