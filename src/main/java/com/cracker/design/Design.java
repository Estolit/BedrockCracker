package com.cracker.design;

import com.cracker.AppFiles;
import com.cracker.minecraft.ChunkPos;
import com.cracker.util.Vec3i;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.cracker.minecraft.MinecraftVersion;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class Design {
	
	public static final List<MinecraftVersion> AVAILABLE_VERSION_LIST = List.of(
			MinecraftVersion.V1_5,
			MinecraftVersion.V1_6,
			MinecraftVersion.V1_7_ONE,
			MinecraftVersion.V1_7_TWO,
			MinecraftVersion.V1_8
		);
    
    private static final ObjectMapper MAPPER = new ObjectMapper();
    
    private final JsonNode root;
    
    private final DesignEntry designEntry;
    public DesignEntry getDesignEntry() { return designEntry; }
    
    private HashMap<ChunkPos, ChunkData> chunkMap = new HashMap<ChunkPos, ChunkData>();
    public HashMap<ChunkPos, ChunkData> getChunkMap() { return chunkMap; }

    public Design(String fileName) throws IOException {
    	
    	this.root = loadRoot(fileName);
    	
    	this.designEntry = MAPPER.treeToValue(root.get("designEntry"), DesignEntry.class);
    }
    
    private JsonNode loadRoot(String fileName) throws IOException {
    	
    	File designFile = AppFiles.getDesignFile(fileName);

    	if (!designFile.isFile()) throw new RuntimeException("Design file not found: " + designFile.getAbsolutePath());

    	return MAPPER.readTree(designFile);
    }

    public void loadChunks() {
    	
    	JsonNode chunks = root.get("chunksEntry");
        
        for (JsonNode chunkNode : chunks) {
        	
            JsonNode pos = chunkNode.get("pos");
            ChunkPos chunkPos = new ChunkPos(pos.get(0).asInt(), pos.get(1).asInt());
            
            int sectionTop = chunkNode.get("sectionTop").asInt();
            
        	int[][] heightmap = new int[16][16];
        	for (JsonNode vec : chunkNode.get("heightmap")) { 
        		heightmap[vec.get(0).asInt()][vec.get(2).asInt()] = vec.get(1).asInt(); 
        	}
        	
        	HashSet<Vec3i> nonAirBlocks = new HashSet<>();
        	for (JsonNode vec : chunkNode.get("nonAirBlocks")) { 
        		nonAirBlocks.add(new Vec3i(vec.get(0).asInt(), vec.get(1).asInt(), vec.get(2).asInt())); 
        	}
        	
        	HashSet<Vec3i> solidBlocks = new HashSet<>();
        	for (JsonNode vec : chunkNode.get("solidBlocks")) {
        		solidBlocks.add(new Vec3i(vec.get(0).asInt(), vec.get(1).asInt(), vec.get(2).asInt())); 
        	}
        	
        	chunkMap.put(chunkPos, new ChunkData(sectionTop, heightmap, nonAirBlocks, solidBlocks));
        }
    }
}
 