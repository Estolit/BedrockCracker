package com.cracker.design;

import com.cracker.AppFiles;
import com.cracker.settings.Settings.Vec3i;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class Design {
	
	public static final String VERSION_1_5 = "1.5.1-1.5.2";
	public static final String VERSION_1_6 = "1.6.1-1.6.4";
	public static final String VERSION_1_7_ONE = "1.7.2-1.7.4";
	public static final String VERSION_1_7_TWO = "1.7.5-1.7.10";
	public static final String VERSION_1_8 = "1.8-1.8.9";
	
	public static final List<String> AVAILABLE_VERSION_LIST = List.of(VERSION_1_5, VERSION_1_6, VERSION_1_7_ONE, VERSION_1_7_TWO, VERSION_1_8);
	
	public static final String SAVESTATE = "Savestate";
	public static final String KOBRA = "Kobra";
	public static final String FLYING_MACHINE = "Flying machine";
    
    public record DesignEntry(String name, List<String> versions, int defaultDelay, int instantLineCalls) {}
    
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
    
    /*
     * JSON loading.
     * 
     * This method loads
     */
    
    private JsonNode loadRoot(String fileName) throws IOException {
    	
    	File designFile = AppFiles.getDesignFile(fileName);

    	if (!designFile.isFile()) throw new RuntimeException("Design file not found: " + designFile.getAbsolutePath());

    	return MAPPER.readTree(designFile);
    }
    
    /*
     * 
     */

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
    
    public record ChunkData(int sectionTop, int[][] heightmap, HashSet<Vec3i> nonAirBlocks, HashSet<Vec3i> solidBlocks) {}
    
    /*
     * Chunk position.
     * 
     * 
     */
    
    public static class ChunkPos {
    	
    	final int x;
    	final int z;
    	
        @JsonCreator
        public ChunkPos(@JsonProperty("x") int x, @JsonProperty("z") int z) {
            this.x = x;
            this.z = z;
        }
        
        public int getX() { return x; }
        public int getZ() { return z; }
        
        @Override
        public int hashCode() {
        	
            int n = 1664525 * this.x + 1013904223;
            int n2 = 1664525 * (this.z ^ 0xDEADBEEF) + 1013904223;
            return n ^ n2;
        }
        
        @Override
        public boolean equals(Object object) {
        	
            if (this == object) {
                return true;
            }
            if (object instanceof ChunkPos) {
                ChunkPos chunkPos = (ChunkPos)object;
                return this.x == chunkPos.x && this.z == chunkPos.z;
            }
            return false;
        }
    }
}
 