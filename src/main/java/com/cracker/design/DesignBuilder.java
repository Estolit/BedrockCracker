package com.cracker.design;

import com.cracker.AppFiles;
import com.cracker.util.Vec3i;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.schematic.Schematic;
import com.cracker.schematic.Schematic.SchematicData;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class DesignBuilder {

    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    
    private static final List<Integer> SOLID_BLOCKS = List.of(); //TODO
    private static final List<Integer> NON_HEIGHT_RAISING_BLOCKS = List.of(); //TODO
    
    private SchematicData schematic;
    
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

    public void generateJson(String name, List<MinecraftVersion> compatibleVersions, int defaultDelay, int instantLineCalls, File schematicFile) throws IOException {
    	
    	ObjectNode root = MAPPER.createObjectNode();
    	
    	ArrayNode chunksEntry = MAPPER.createArrayNode();
    	
        ObjectNode metadata = MAPPER.createObjectNode();

        metadata.put("name", name);
        metadata.set("compatibleVersions", MAPPER.valueToTree(compatibleVersions));
        metadata.put("defaultDelay", defaultDelay);
        metadata.put("instantLineCalls", instantLineCalls);
    	
        schematic = Schematic.load(schematicFile);
        
        for (int chunkPosX = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX++) {
        	for (int chunkPosZ = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ++) {
        		
        		int maxY = -1;
        		
        		int worldPosX = (chunkPosX + Minecraft.MAX_SPAWNING_CHUNK_DISTANCE) * Minecraft.CHUNK_SIDE_LENGTH;
        		int worldPosZ = (chunkPosZ + Minecraft.MAX_SPAWNING_CHUNK_DISTANCE) * Minecraft.CHUNK_SIDE_LENGTH;
        		
        		List<Vec3i> chunkHeightmap = new ArrayList<>();
				List<Vec3i> nonAirBlocks = new ArrayList<>();
				List<Vec3i> solidBlocks = new ArrayList<>();
        		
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
        		        		
        		        		chunkHeightmap.add(new Vec3i(dx, dy, dz));
        		        		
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

                ObjectNode chunkObj = MAPPER.createObjectNode();

                ArrayNode pos = MAPPER.createArrayNode();
                pos.add(chunkPosX);
                pos.add(chunkPosZ);

                chunkObj.putArray("pos").add(chunkPosX).add(chunkPosZ);
                chunkObj.put("sectionTop", maxY | (Minecraft.CHUNK_SIDE_LENGTH - 1));
                
                ArrayNode heightmapNode = MAPPER.createArrayNode();
            	
                for (Vec3i block : chunkHeightmap) { heightmapNode.add(MAPPER.createArrayNode().add(block.x()).add(block.y()).add(block.z())); }
                
                chunkObj.set("heightmap", heightmapNode);
                
                ArrayNode nonAirBlocksNode = MAPPER.createArrayNode();
                
                for (Vec3i block : nonAirBlocks) { nonAirBlocksNode.add(MAPPER.createArrayNode().add(block.x()).add(block.y()).add(block.z())); }
                
                chunkObj.set("nonAirBlocks", nonAirBlocksNode);
                
                ArrayNode solidBlocksNode = MAPPER.createArrayNode();
                
                for (Vec3i block : solidBlocks) { solidBlocksNode.add(MAPPER.createArrayNode().add(block.x()).add(block.y()).add(block.z())); }
                
                chunkObj.set("solidBlocks", solidBlocksNode);
                
                chunksEntry.add(chunkObj);
        	}
        }

        root.set("metadata", metadata);
        root.set("chunks", chunksEntry);

        File outputFile = AppFiles.getDesignFile(name);
        
		outputFile.getParentFile().mkdirs();
		
		MAPPER.writeValue(outputFile, root);
    }
}