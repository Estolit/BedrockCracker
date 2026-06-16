package com.cracker.design;

import com.cracker.settings.Settings.Vec3i;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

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
	
	public static final String SAVESTATE = "Savestate";
	public static final String KOBRA = "Kobra";
	public static final String FLYING_MACHINE = "Flying machine";
	public static final String CUSTOM = "Custom";
    
    public record DesignEntry(String name, List<String> versions, Vec3i controlPlayerPos, Vec3i extraPlayerPos, int instantLineCalls) {}
    
    public static final List<DesignEntry> designs = List.of(
    	    new DesignEntry(
	    	    	SAVESTATE,
	    	        List.of("1.5", "1.6", "1.7", "1.8"),
	    	        new Vec3i(8, 2, 0),
	    	        new Vec3i(7, 2, 0),
	    	        0
    	    ),
    	    new DesignEntry(
	    	        KOBRA,
	    	        List.of("1.5", "1.6", "1.7", "1.8"),
	    	        new Vec3i(8, 2, 0),
	    	        new Vec3i(7, 2, 0),
	    	        22
    	    ),
    	    new DesignEntry(
	    	    	FLYING_MACHINE,
	    	        List.of("1.8"),
	    	        new Vec3i(8, 2, 0),
	    	        new Vec3i(7, 2, 0),
	    	        999 //TODO
    	    ),
    	    new DesignEntry(
    	    		CUSTOM,
	    	        List.of("1.5", "1.6", "1.7", "1.8"),
	    	        null,
	    	        null,
	    	        -1
    	    ));
    
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final JsonNode root;
    
    private final String design;
    private final String version;
    private final File schematicFile;

    public Design(String design, String version, File schematicFile) {
    	
        this.design = design;
        this.version = version;
        this.schematicFile = schematicFile;
        this.root = loadJson();
    }
    
    /*
     * JSON loading.
     * 
     * This method loads
     */

    private JsonNode loadJson() {
    	
        try {

            if (design.equals(CUSTOM)) {
            	
                return DesignBuilder.generateJson(schematicFile, CUSTOM, version);
            }

            String path = "designs/" + design + "_" + version + ".json";

            try (InputStream is = Design.class.getClassLoader().getResourceAsStream(path)) {
            	
                if (is == null) {
                	
                    throw new RuntimeException("Design file not found: " + path);
                }
                
                return MAPPER.readTree(is);
            }

        } catch (IOException e) {
        	
            throw new RuntimeException("Failed to load design JSON", e);
        }
    }
    
    public Chunk loadChunk(int cx, int cz) {

        for (JsonNode chunkNode : root) {
            JsonNode pos = chunkNode.get("pos");

            int chunkX = pos.get(0).asInt();
            int chunkZ = pos.get(1).asInt();

            if (chunkX == cx && chunkZ == cz) {
                return new Chunk(chunkX, chunkZ, chunkNode);
            }
        }

        return new Chunk(cx, cz, null);
    }
    
    public class Chunk {
    	
        public final int x;
        public final int z;
        public final int sectionBase;
        public final boolean isVoid;
        private final JsonNode heightmap;

        public Chunk(int x, int z, JsonNode chunkNode) {
        	
            this.x = x;
            this.z = z;
            this.isVoid = chunkNode == null;
            this.sectionBase = !this.isVoid ? chunkNode.get("sectionBase").asInt() : 0;
            this.heightmap = !this.isVoid ? chunkNode.get("sectionBase") : null;
            
        }
        
        public int getHeightAt(int x, int z) {
        	
        	for (JsonNode node : heightmap) {
        		
        		if (x == node.get("x").asInt() && z == node.get("z").asInt()) {
        			
        			return node.get("y").asInt();
        		}

        	}
        	
			return 0;
        }
    }
    
}
 