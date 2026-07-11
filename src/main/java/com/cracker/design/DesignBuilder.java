package com.cracker.design;

import com.cracker.manipulation.Simulation;
import com.cracker.design.Schematic.SchematicData;
import com.cracker.settings.Settings.Vec3i;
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
    
    private SchematicData schematic;
    private ArrayNode designNode;
    private final String version;
    
    public ArrayNode getDesignNode() { return designNode; }
    
    public DesignBuilder(String version) {
    	
    	this.version = version;
    	this.designNode = MAPPER.createArrayNode();
    	
    }
    
    /*
     * JSON file generation from SchematicData.
     * 
     * This method will generate a JSON file that will store information about the height values in a design, so that the mob spawning simulation can operate.
     * The first thing it does is loading the SchematicData from the schematic file at the provided path.
     * Then it generates a heightmap from it. This heightmap will cover the whole design.
     * For every position with a height equal or greater than 0, the method will calculate chunk coordinates and local coordinates inside that chunk.
     * A ChunkBuilder instance will be generated if a block position searches for it and it doesn't exist yet.
     * They store a local heightmap that is later used by the method to calculate the value of sectionBase, the highest block in a chunk floored to the closest multiple of 16.
     * An ArrayNode is created and the info is added as follows: [{"pos" : [ chunkX, chunkZ ], "sectionBase" : sectionBase, "heightmap" : [{ "x" : x, "y" : y, "z" : z}, ... ]}, ... ]
     * At the end, the ArrayNode is returned and the JSON file is written to disk.
     */

    public void generateJson(File path, String name) throws IOException {
    	
        schematic = Schematic.load(path);
        
        for (int chunkPosX = -Simulation.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX <= Simulation.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX++) {
        	for (int chunkPosZ = -Simulation.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ <= Simulation.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ++) {
        		
        		int maxY = -1;
        		
        		int worldPosX = (chunkPosX + Simulation.MAX_SPAWNING_CHUNK_DISTANCE) * Simulation.CHUNK_SIDE_LENGTH;
        		int worldPosZ = (chunkPosZ + Simulation.MAX_SPAWNING_CHUNK_DISTANCE) * Simulation.CHUNK_SIDE_LENGTH;
        		
        		List<Vec3i> chunkHeightmap = new ArrayList<>();
				List<Vec3i> invalidBlocks = new ArrayList<>();
        		
        		for (int dx = 0; dx < Simulation.CHUNK_SIDE_LENGTH; dx++) {
        			for (int dz = 0; dz < Simulation.CHUNK_SIDE_LENGTH; dz++) {
        				
        				int x = worldPosX + dx;
        				int z = worldPosZ + dz;
        				int y = getHeightAt(x, z);
        				
        				maxY = y > maxY ? y : maxY;
        				
        				chunkHeightmap.add(new Vec3i(x, y, z));
        				
        				for (int dy = 0; dy <= y; dy++) {
        					
        					if (isInvalidBlock(x, dy, z)) {
        						
        					    invalidBlocks.add(new Vec3i(dx, dy, dz));
        					}
        				}
        			}
        		}
        		
        		if (maxY < 0) { continue; }

                ObjectNode chunkObj = MAPPER.createObjectNode();

                ArrayNode pos = MAPPER.createArrayNode();
                pos.add(chunkPosX);
                pos.add(chunkPosZ);

                chunkObj.putArray("pos").add(chunkPosX).add(chunkPosZ);
                chunkObj.put("sectionTop", maxY | (Simulation.CHUNK_SIDE_LENGTH - 1));
                
                ArrayNode heightmapNode = MAPPER.createArrayNode();
            	
                if (version.equals(Design.VERSION_1_8)) {
                    
                    for (Vec3i block : chunkHeightmap) { heightmapNode.add(MAPPER.createArrayNode().add(block.x()).add(block.y()).add(block.z())); }
                }
                
                chunkObj.set("heightmap", heightmapNode);
                
                ArrayNode invalidBlocksNode = MAPPER.createArrayNode();
                
                for (Vec3i block : invalidBlocks) { invalidBlocksNode.add(MAPPER.createArrayNode().add(block.x()).add(block.y()).add(block.z())); }
                
                chunkObj.set("invalidBlocks", invalidBlocksNode);
                
                designNode.add(chunkObj);
        	}
        }

        String outputName = name + "_" + version + ".json";
        MAPPER.writeValue(new File(outputName), designNode);

        System.out.println("Heightmap saved to: " + outputName);
        System.out.println("Schematic: " + path.getName());
        System.out.println("Version: " + version);

    }

    private int getHeightAt(int x, int z) {
    	
        int height = schematic.height();
        
        int topY = -1;

        for (int y = height - 1; y >= 0; y--) {
            
            if (schematic.getBlockId(x, y, z) != 0) { // Add here the rest of block IDs that won't raise the heightmap.
            	
                topY = y;
                break;
            }
        }
        
        return topY;
    }
    
    private boolean isInvalidBlock(int x, int y, int z) {
    	
    	boolean invalid = false;
    	
    	if (version.equals(Design.VERSION_1_8)) {
    		
    		// Here we need to check for every non-solid block ID. TODO
    		
    	} else {
    		
    		invalid = schematic.getBlockId(x, y, z) != 0 &&
    				schematic.getBlockId(x, y, z) != 19;
    		
    		
    	}
    	return invalid;
    }
}