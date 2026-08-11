package com.cracker.design;

import com.cracker.util.Vec3i;
import com.cracker.minecraft.ChunkData;
import com.cracker.minecraft.ChunkPos;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.schematic.Schematic;
import com.cracker.schematic.Schematic.SchematicData;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public final class DesignBuilder {
    
    private static final List<Integer> SOLID_BLOCKS = List.of(); //TODO
    private static final List<Integer> NON_HEIGHT_RAISING_BLOCKS = List.of(); //TODO
    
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

    public Design build(String name, List<MinecraftVersion> compatibleVersions, int defaultDelay, int instantLineCalls, File schematicFile) throws IOException {
    	
        SchematicData schematic = Schematic.load(schematicFile);
        
        HashMap<ChunkPos, ChunkData> chunkMap = new HashMap<ChunkPos, ChunkData>();
        
        for (int chunkPosX = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX++) {
        	for (int chunkPosZ = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ++) {
        		
        		int maxY = -1;
        		
        		int worldPosX = (chunkPosX + Minecraft.MAX_SPAWNING_CHUNK_DISTANCE) * Minecraft.CHUNK_SIDE_LENGTH;
        		int worldPosZ = (chunkPosZ + Minecraft.MAX_SPAWNING_CHUNK_DISTANCE) * Minecraft.CHUNK_SIDE_LENGTH;
        		
        		int[][] chunkHeightmap = compatibleVersions.contains(MinecraftVersion.V1_8) ? new int[16][16] : null;
				HashSet<Vec3i> nonAirBlocks = new HashSet<Vec3i>();
				HashSet<Vec3i> solidBlocks = new HashSet<Vec3i>();
        		
        		for (int dx = 0; dx < Minecraft.CHUNK_SIDE_LENGTH; dx++) {
        			for (int dz = 0; dz < Minecraft.CHUNK_SIDE_LENGTH; dz++) {
        				
        				int x = worldPosX + dx;
        				int z = worldPosZ + dz;
        				int y = -1;
        				
        		        for (int dy = schematic.height() - 1; dy >= 0; dy--) {
        		        	
        		        	int id = schematic.getBlockId(x, dy, z);
        		        	
        		        	if (id == 0) continue;
        		        	
        		        	if (!compatibleVersions.contains(MinecraftVersion.V1_8)) {

        		        		y = dy;
        		        		break;
        		        	}
        		        	
        		        	if (!NON_HEIGHT_RAISING_BLOCKS.contains(schematic.getBlockId(x, dy, z))) {
        		        		
        		        		chunkHeightmap[dx][dz] = dy;
        		        		
        		        		y = dy;
        		        		break;
        		        	}
        		        }
        		        
        				maxY = y > maxY ? y : maxY;
        				
        				for (int dy = 0; dy <= y; dy++) {
        					
        		        	if (compatibleVersions.contains(MinecraftVersion.V1_8)) {
        		        		
        		        		if (SOLID_BLOCKS.contains(schematic.getBlockId(x, dy, z))) solidBlocks.add(new Vec3i(dx, dy, dz));
        		        		
        		        	} else {
        		        		
            					if (schematic.getBlockId(x, dy, z) != 0) nonAirBlocks.add(new Vec3i(dx, dy, dz));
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