package com.cracker.design;

import com.cracker.settings.Settings.Vec3i;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class Design {
	
	/*
	 * Design entries.
	 * 
	 * These store information about the versions every different design supports and the players coordinates in them.
	 * They let the GUI know what design to display depending on the version selected.
	 * There are currently three official designs: Savestate based, kobra based and flying machine based.
	 * Additionally, the user is able to choose a custom design too.
	 */
	
	public static final String VERSION_1_5 = "1.5.1-1.5.2";
	public static final String VERSION_1_6 = "1.6.1-1.6.4";
	public static final String VERSION_1_7_ONE = "1.7.2-1.7.4";
	public static final String VERSION_1_7_TWO = "1.7.5-1.7.10";
	public static final String VERSION_1_8 = "1.8-1.8.9";
	
	public static final List<String> AVAILABLE_VERSION_LIST = List.of(VERSION_1_5, VERSION_1_6, VERSION_1_7_ONE, VERSION_1_7_TWO, VERSION_1_8);
	
	public static final String SAVESTATE = "Savestate";
	public static final String KOBRA = "Kobra";
	public static final String FLYING_MACHINE = "Flying machine";
	public static final String CUSTOM = "Custom";
    
    public record DesignEntry(String name, List<String> versions, int defaultDelay, int instantLineCalls) {}
    
    public static final List<DesignEntry> DESIGNS = List.of(
    	    new DesignEntry(
	    	    	SAVESTATE,
	    	        List.of(VERSION_1_5, VERSION_1_6, VERSION_1_7_ONE, VERSION_1_7_TWO, VERSION_1_8),
	    	        1561,
	    	        0
    	    ),
    	    new DesignEntry(
	    	        KOBRA,
	    	        List.of(VERSION_1_5, VERSION_1_6, VERSION_1_7_ONE, VERSION_1_7_TWO, VERSION_1_8),
	    	        1561,
	    	        22
    	    ),
    	    new DesignEntry(
	    	    	FLYING_MACHINE,
	    	        List.of(VERSION_1_8),
	    	        1561,
	    	        999 //TODO
    	    ),
    	    new DesignEntry(
    	    		CUSTOM,
	    	        List.of(VERSION_1_5, VERSION_1_6, VERSION_1_7_ONE, VERSION_1_7_TWO, VERSION_1_8),
	    	        -1,
	    	        -1
    	    ));
    
    private static final ObjectMapper MAPPER = new ObjectMapper();
    
    private final String design;
    private final String version;
    private final File schematicFile;
    
    private HashMap<ChunkPos, ChunkData> chunkMap;
    public HashMap<ChunkPos, ChunkData> getChunkMap() { return chunkMap; }

    public Design(String design, String version, File schematicFile) throws IOException {
    	
        this.design = design;
        this.version = version;
        this.schematicFile = schematicFile;
        this.chunkMap = new HashMap<ChunkPos, ChunkData>();
        
        loadChunks();
    }
    
    /*
     * JSON loading.
     * 
     * This method loads
     */

    private void loadChunks() throws IOException {
    	
    	JsonNode root;
    	
        if (design.equals(CUSTOM)) {
        	
        	DesignBuilder designBuilder = new DesignBuilder(version);
        	designBuilder.generateJson(schematicFile, CUSTOM);
            root = designBuilder.getDesignNode();
            
        } else {
        	
        	String path = "designs/" + design + "_" + version + ".json";
        	
        	InputStream is = Design.class.getClassLoader().getResourceAsStream(path);
        	
            if (is == null) {
            	
                throw new RuntimeException("Design file not found: " + path);
            }
            
            root = MAPPER.readTree(is);
        }
        
        for (JsonNode chunkNode : root) {
        	
            JsonNode pos = chunkNode.get("pos");
            ChunkPos chunkPos = new ChunkPos(pos.get(0).asInt(), pos.get(1).asInt());
            
            int sectionTop = chunkNode.get("sectionTop").asInt();
            
            if (version.equals(VERSION_1_8)) {}

        	int[][] heightmap = new int[16][16];
        	for (JsonNode vec : chunkNode.get("heightmap")) { 
        		heightmap[vec.get(0).asInt()][vec.get(2).asInt()] = vec.get(1).asInt(); 
        	}
        	
        	HashSet<Vec3i> invalidBlocks = new HashSet<>();
        	for (JsonNode vec : chunkNode.get("invalidBlocks")) { 
        		invalidBlocks.add(new Vec3i(vec.get(0).asInt(), vec.get(1).asInt(), vec.get(2).asInt())); 
        	}
        	
        	chunkMap.put(chunkPos, new ChunkData(sectionTop, heightmap, invalidBlocks));
        }
    }
    
    public record ChunkData(int sectionTop, int[][] heightmap, HashSet<Vec3i> invalidBlocks) {}
    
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
 