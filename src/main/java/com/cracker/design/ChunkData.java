package com.cracker.design;

import java.util.HashSet;

import com.cracker.util.Vec3i;

public record ChunkData(int sectionTop, int[][] heightmap, HashSet<Vec3i> nonAirBlocks,
                        HashSet<Vec3i> solidBlocks) {

}
