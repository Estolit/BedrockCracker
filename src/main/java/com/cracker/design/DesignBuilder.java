package com.cracker.design;

import com.cracker.minecraft.BlockPos;
import com.cracker.minecraft.ChunkData;
import com.cracker.minecraft.ChunkPos;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.schematic.Schematic.SchematicData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public final class DesignBuilder {
    private static final List<Integer> SOLID_BLOCKS = List.of(1, 2, 3, 7, 12, 13, 14, 15, 16, 17, 19, 21, 22, 23, 25, 35, 41, 42, 43, 44, 47, 48, 49, 52, 56, 57, 58, 61, 62, 73, 74, 82, 84, 87, 88, 91, 97, 99, 100, 110, 121, 125, 126, 129, 133, 137, 152, 153, 158, 159, 162, 168, 170, 172, 173, 181, 182);
private static final List<Integer> NON_HEIGHT_RAISING_BLOCKS = List.of(0, 6, 8, 9, 10, 11, 18, 20, 26, 27, 28, 29, 30, 31, 32, 33, 34, 36, 37, 38, 50, 51, 52, 53, 54, 55, 59, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 75, 76, 77, 78, 79, 81, 83, 85, 90, 92, 93, 94, 95, 96, 101, 102, 104, 105, 106, 107, 108, 109, 111, 113, 114, 115, 116, 117, 118, 119, 120, 122, 127, 128, 130, 131, 132, 134, 135, 136, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 154, 156, 157, 160, 161, 163, 164, 165, 166, 167, 171, 175, 178, 180, 183, 184, 185, 186, 187, 188, 189, 190, 191, 192, 193, 194, 195, 196, 197);
    //private static final List<Integer> SOLID_BLOCKS = List.of(); //TODO
    //private static final List<Integer> NON_HEIGHT_RAISING_BLOCKS = List.of(); //TODO
    // lol edited ^ this on my phone so sorry for terrible indentation

    /*
     * JSON file generation from SchematicData.
     * 
     * This method will generate a JSON file that will store crucial information about a design, so that the mob spawning simulation can operate.
     * The first thing it does is loading the SchematicData from the schematic file at the provided path.
     * Then it loops through every chunk in the 15x15 grid the schematic covers.
     * Inside every chunk, it will loop through every (x, z) coordinate, and measure the height.
     * After the highest block in a column has been found, the rest of the column is searched.
     * Whenever any block is found, it will be stored in the nonAirBlocks list of block positions.
     * Whenever any solid block is found, it will be stored in the solidBlocks list of block positions.
     * That way, every non-empty chunk will contain the following information: A heightmap, every non-air block position, and the highest block in the chunk.
     * Finally two entries are added to the ObjectNode and written to disk as a JSON file.
     * The designEntry, provided as an argument to the method, that contains the name of the design, the compatible versions, and the default gametick count and instant line calls.
     * The chunksEntry, containing the relative to the player ChunkPos, the heightmap, the non-air blocks, the solid blocks and the sectionTop, calculated from the highest block in the chunk.
     */

    public Design build(String name, List<MinecraftVersion> compatibleVersions, int defaultDelay, int instantLineCalls, SchematicData schematicData) {
        
        HashMap<ChunkPos, ChunkData> chunkMap = new HashMap<ChunkPos, ChunkData>();
        
        for (int chunkPosX = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX++) {
        	for (int chunkPosZ = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ++) {
        		
        		int maxY = -1;
        		
        		int worldPosX = (chunkPosX + Minecraft.MAX_SPAWNING_CHUNK_DISTANCE) * Minecraft.CHUNK_SIDE_LENGTH;
        		int worldPosZ = (chunkPosZ + Minecraft.MAX_SPAWNING_CHUNK_DISTANCE) * Minecraft.CHUNK_SIDE_LENGTH;
        		
        		int[][] chunkHeightmap = compatibleVersions.contains(MinecraftVersion.v1_8_to_1_8_9) ? new int[16][16] : null;
				HashSet<BlockPos> nonAirBlocks = new HashSet<BlockPos>();
				HashSet<BlockPos> solidBlocks = new HashSet<BlockPos>();
        		
        		for (int dx = 0; dx < Minecraft.CHUNK_SIDE_LENGTH; dx++) {
        			for (int dz = 0; dz < Minecraft.CHUNK_SIDE_LENGTH; dz++) {
        				
        				int x = worldPosX + dx;
        				int z = worldPosZ + dz;
        				int y = -1;
        				
        		        for (int dy = schematicData.height() - 1; dy >= 0; dy--) {
        		        	
        		        	int id = schematicData.getBlockId(x, dy, z);
        		        	
        		        	if (id == 0) continue;
        		        	
        		        	if (!compatibleVersions.contains(MinecraftVersion.v1_8_to_1_8_9)) {

        		        		y = dy;
        		        		break;
        		        	}
        		        	
        		        	if (!NON_HEIGHT_RAISING_BLOCKS.contains(schematicData.getBlockId(x, dy, z))) {
        		        		
        		        		chunkHeightmap[dx][dz] = dy;
        		        		
        		        		y = dy;
        		        		break;
        		        	}
        		        }
        		        
        				maxY = y > maxY ? y : maxY;
        				
        				for (int dy = 0; dy <= y; dy++) {
        					
        		        	if (compatibleVersions.contains(MinecraftVersion.v1_8_to_1_8_9)) {
        		        		
        		        		if (SOLID_BLOCKS.contains(schematicData.getBlockId(x, dy, z))) solidBlocks.add(new BlockPos(dx, dy, dz));
        		        		
        		        	} else {
        		        		
            					if (schematicData.getBlockId(x, dy, z) != 0) nonAirBlocks.add(new BlockPos(dx, dy, dz));
        		        	}
        				}
        			}
        		}
        		
        		if (maxY < 0) continue;
        		
                int sectionTop = maxY | (Minecraft.CHUNK_SIDE_LENGTH - 1);
                
                ChunkPos chunkPos = new ChunkPos(chunkPosX, chunkPosZ);
        		ChunkData chunkData = new ChunkData(sectionTop, chunkHeightmap, nonAirBlocks, solidBlocks);
        		
        		chunkMap.put(chunkPos, chunkData);
        	}
        }
        
        return new Design(name, compatibleVersions, defaultDelay, instantLineCalls, chunkMap);
    }
}