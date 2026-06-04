package com.cracker.design;

import com.cracker.design.Schematic.SchematicData;
import com.cracker.settings.Settings.Vec3i;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DesignBuilder {

    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    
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

    public static ArrayNode generateJson(File path, String name, String version) {
    	
        try {
        	
            SchematicData schematic = Schematic.load(path);
            List<Vec3i> heightmap = heightmap(schematic);

            Map<String, ChunkBuilder> chunks = new LinkedHashMap<>();

            for (Vec3i pos : heightmap) {

                if (pos.y() < 0) continue;

                int chunkX = Math.floorDiv(pos.x() - 112, 16);
                int chunkZ = Math.floorDiv(pos.z() - 112, 16);

                int localX = Math.floorMod(pos.x() - 112, 16);
                int localZ = Math.floorMod(pos.z() - 112, 16);

                String chunkKey = chunkX + "," + chunkZ;
                ChunkBuilder chunk = chunks.computeIfAbsent(chunkKey, k -> new ChunkBuilder(chunkX, chunkZ));
                
                if (version.equals("1.8")) {
                	
		            ObjectNode heightEntry = MAPPER.createObjectNode();
		            
		            heightEntry.put("x", localX);
		            heightEntry.put("y", pos.y());
		            heightEntry.put("z", localZ);
		            
		            chunk.heightmap.add(heightEntry);  
                }

                if (pos.y() > chunk.maxY) {
                	
                    chunk.maxY = pos.y();
                }
            }

            ArrayNode finalOutput = MAPPER.createArrayNode();

            for (ChunkBuilder chunk : chunks.values()) {
                ObjectNode chunkObj = MAPPER.createObjectNode();

                ArrayNode pos = MAPPER.createArrayNode();
                pos.add(chunk.x);
                pos.add(chunk.z);

                chunkObj.putArray("pos").add(chunk.x).add(chunk.z);
                chunkObj.put("sectionBase", chunk.maxY < 0 ? 0 : Math.floorDiv(chunk.maxY, 16) * 16);
                chunkObj.set("heightmap", chunk.heightmap);

                finalOutput.add(chunkObj);
            }

            String outputName = name + "_" + version + ".json";
            MAPPER.writeValue(new File(outputName), finalOutput);

            System.out.println("Heightmap saved to: " + outputName);
            System.out.println("Schematic: " + path.getName());
            System.out.println("Version: " + version);
            System.out.println("Chunks exported: " + chunks.size());

            return finalOutput;

        } catch (IOException e) {
            System.err.println("Error loading schematic: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /*
     * Heightmap generation.
     * 
     * The method below will generate a list of 3D vectors. 
     * It will cover all (x,z) positions in the schematic boundaries, and will search the highest non-air block in their columns.
     * The schematic boundaries are read from the SchematicData.
     */

    private static List<Vec3i> heightmap(SchematicData schematic) {
    	
        int width = schematic.width();
        int height = schematic.height();
        int length = schematic.length();
        
        List<Vec3i> posList= new ArrayList<>();
        
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
            	
                int topY = -1;

                for (int y = height - 1; y >= 0; y--) {
                    
                    if (schematic.getBlockId(x, y, z) != 0) { // Add here the rest of block IDs that won't raise the heightmap.
                    	
                        topY = y;
                        break;
                    }
                }
                
                posList.add(new Vec3i(x,topY,z));
            }
        }
        
        return posList;
    }

    private static final class ChunkBuilder {
        final int x;
        final int z;
        int maxY = -1;
        final ArrayNode heightmap = MAPPER.createArrayNode();

        ChunkBuilder(int x, int z) {
            this.x = x;
            this.z = z;
        }
    }
}