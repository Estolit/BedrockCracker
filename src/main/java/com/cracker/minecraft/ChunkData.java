package com.cracker.minecraft;

import java.util.HashSet;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChunkData(

	int sectionTop,
	
	int[][] heightmap,

	HashSet<BlockPos> nonAirBlocks,
	HashSet<BlockPos> solidBlocks

) {

}