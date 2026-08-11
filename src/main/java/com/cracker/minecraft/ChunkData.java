package com.cracker.minecraft;

import java.util.HashSet;

import com.cracker.util.Vec3i;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChunkData(

	int sectionTop,
	
	int[][] heightmap,

	HashSet<Vec3i> nonAirBlocks,
	HashSet<Vec3i> solidBlocks

) {

}