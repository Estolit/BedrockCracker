package com.cracker.design;

import com.cracker.minecraft.ChunkData;
import com.cracker.minecraft.ChunkPos;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.util.Vec3i;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class DesignLoader {
	 
    private static final ObjectMapper MAPPER = new ObjectMapper();
    
    public Design load(File file) throws IOException {

        JsonNode root = MAPPER.readTree(file);
        JsonNode metadata = root.get("metadata");
        JsonNode chunks = MAPPER.readTree(file).get("chunks");

        String name = metadata.get("name").asText();

        List<MinecraftVersion> compatibleVersions = MAPPER.convertValue(metadata.get("compatibleVersions"), new TypeReference<List<MinecraftVersion>>() {});

        int defaultDelay = metadata.get("defaultDelay").asInt();
        int instantLineCalls = metadata.get("instantLineCalls").asInt();
    	
    	HashMap<ChunkPos, ChunkData> chunkMap = new HashMap<ChunkPos, ChunkData>();
        
        for (JsonNode chunk : chunks) {
        	
            JsonNode pos = chunk.get("pos");
            ChunkPos chunkPos = new ChunkPos(pos.get(0).asInt(), pos.get(1).asInt());
            
            int sectionTop = chunk.get("sectionTop").asInt();
            
        	int[][] heightmap = new int[16][16];
        	for (JsonNode vec : chunk.get("heightmap")) { 
        		heightmap[vec.get(0).asInt()][vec.get(2).asInt()] = vec.get(1).asInt(); 
        	}
        	
        	HashSet<Vec3i> nonAirBlocks = new HashSet<>();
        	for (JsonNode vec : chunk.get("nonAirBlocks")) { 
        		nonAirBlocks.add(new Vec3i(vec.get(0).asInt(), vec.get(1).asInt(), vec.get(2).asInt())); 
        	}
        	
        	HashSet<Vec3i> solidBlocks = new HashSet<>();
        	for (JsonNode vec : chunk.get("solidBlocks")) {
        		solidBlocks.add(new Vec3i(vec.get(0).asInt(), vec.get(1).asInt(), vec.get(2).asInt())); 
        	}
        	
        	chunkMap.put(chunkPos, new ChunkData(sectionTop, heightmap, nonAirBlocks, solidBlocks));
        }
    	
    	return new Design(
    			file, 
    			name,
    			compatibleVersions,
    			defaultDelay,
    			instantLineCalls,
    			chunkMap);
    }
}
 