package com.cracker;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.simple.JSONObject;

public class Designs {
	
    public static int[] customControlledPlayerCoords = new int[]{8, 0, 8};
    public static int[] customExtraPlayerCoords = new int[]{12, 0, 12};
    public static final List<Map<String, Object>> designs = List.of(
            Map.of(
                    "name", "Savestate",
                    "versions", List.of("1.5", "1.6", "1.7", "1.8"),
                    "controllingPlayerCoords", new int[]{8, 2, 0},
                    "extraPlayersCoords", new int[]{7, 2, 0}
            ),
            Map.of(
                    "name", "Kobra",
                    "versions", List.of("1.5", "1.6", "1.7"),
                    "controllingPlayerCoords", new int[]{8, 2, 0},
                    "extraPlayersCoords", new int[]{7, 5, 0}
            ),
            Map.of(
                    "name", "Flying machine",
                    "versions", List.of("1.8"),
                    "controllingPlayerCoords", new int[]{8, 2, 0},
                    "extraPlayersCoords", new int[]{7, 8, 0}
            ),
            Map.of(
                    "name", "Custom",
                    "versions", List.of("1.5", "1.6", "1.7", "1.8"),
                    "controllingPlayerCoords", worldToLocalCoords(customControlledPlayerCoords),
                    "extraPlayersCoords", worldToLocalCoords(customExtraPlayerCoords)

            )
    );


    public static void loadHeightmap(File path, String name) {
        try {
            // Load schematic
            Schematic.SchematicData schematic = Schematic.load(path);
            Map<String, Integer> heightmap = getStringIntegerMap(schematic);

            // Organize into chunks
            Map<String, Map<String, Map<String, Object>>> chunks = new HashMap<>();

            // Align block (like Python align_block = (112, 112))
            int alignBlockX = 112;
            int alignBlockZ = 112;

            // Minecraft version (default: 1.8)
            String version = Settings.gameVersion;

            // Build chunk heightmaps using local coordinates
            for (Map.Entry<String, Integer> entry : heightmap.entrySet()) {
                String[] coords = entry.getKey().split(",");
                int sx = Integer.parseInt(coords[0]);
                int sz = Integer.parseInt(coords[1]);
                int sy = entry.getValue();

                if (sy < 0) continue;

                // Calculate chunk and local coordinates directly from schematic coords
                int chunkX = Math.floorDiv(sx - alignBlockX, 16);
                int chunkZ = Math.floorDiv(sz - alignBlockZ, 16);

                // Calculate local coordinates (0-15)
                int localX = ((sx - alignBlockX) % 16 + 16) % 16;
                int localZ = ((sz - alignBlockZ) % 16 + 16) % 16;

                String chunkKey = chunkX + "," + chunkZ;

                if (!chunks.containsKey(chunkKey)) {
                    Map<String, Map<String, Object>> chunkData = new HashMap<>();
                    chunkData.put("heightmap", new HashMap<>());
                    chunks.put(chunkKey, chunkData);
                }

                // Get block ID at the heightmap position
                int blockId = schematic.getBlockId(sx, sy, sz);
                int blockData = schematic.getBlockData(sx, sy, sz);

                // Create block info object with local Y coordinate
                Map<String, Object> blockInfo = new HashMap<>();
                blockInfo.put("y", sy);
                blockInfo.put("id", blockId);
                blockInfo.put("data", blockData);

                String localKey = localX + "," + localZ;
                chunks.get(chunkKey).get("heightmap").put(localKey, blockInfo);
            }

            // Calculate sectionBase for each chunk
            for (Map.Entry<String, Map<String, Map<String, Object>>> chunkEntry : chunks.entrySet()) {
                String chunkKey = chunkEntry.getKey();
                Map<String, Map<String, Object>> chunkData = chunkEntry.getValue();
                Map<String, Object> heightmapData = chunkData.get("heightmap");

                // Find max Y in chunk
                int maxY = -1;
                for (Map.Entry<String, Object> entry : heightmapData.entrySet()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> blockInfo = (Map<String, Object>) entry.getValue();
                    int y = (int) blockInfo.get("y");
                    if (y > maxY) {
                        maxY = y;
                    }
                }

                // Calculate section base (floor to nearest multiple of 16)
                int sectionBase = (maxY / 16) * 16;
                chunkData.put("sectionBase", Collections.singletonMap("value", sectionBase));
            }

            // Build final JSON structure
            Map<String, Object> finalOutput = new HashMap<>();
            Map<String, Object> chunksOutput = new HashMap<>();

            for (Map.Entry<String, Map<String, Map<String, Object>>> entry : chunks.entrySet()) {
                String chunkKey = entry.getKey();
                Map<String, Map<String, Object>> chunkData = entry.getValue();

                if ("1.8".equals(version)) {
                    Map<String, Object> chunkOutput = new HashMap<>();
                    chunkOutput.put("heightmap", chunkData.get("heightmap"));
                    chunkOutput.put("sectionBase", chunkData.get("sectionBase"));
                    chunksOutput.put(chunkKey, chunkOutput);
                } else {
                    Map<String, Object> chunkOutput = new HashMap<>();
                    chunkOutput.put("sectionBase", chunkData.get("sectionBase"));
                    chunksOutput.put(chunkKey, chunkOutput);
                }
            }

            finalOutput.put("chunks", chunksOutput);

            // Save to JSON file
            JSONObject json = new JSONObject(finalOutput);
            String outputName = name + "_" + version + ".json";

            try (FileWriter file = new FileWriter(outputName)) {
                file.write(json.toString());
                System.out.println("Heightmap saved to: " + outputName);
                System.out.println("Schematic: " + path.getName());
                System.out.println("Version: " + version);
                System.out.println("Chunks exported: " + chunks.size());
            }

        } catch (IOException e) {
            System.err.println("Error loading schematic: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Map<String, Integer> getStringIntegerMap(Schematic.SchematicData schematic) {
        int width = schematic.width();
        int height = schematic.height();
        int length = schematic.length();

        // Calculate heightmap
        Map<String, Integer> heightmap = new HashMap<>();
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                int topY = -1;
                // Find top non-air block
                for (int y = height - 1; y >= 0; y--) {
                    int blockId = schematic.getBlockId(x, y, z);
                    if (blockId != 0) { // 0 = air
                        topY = y;
                        break;
                    }
                }
                String key = x + "," + z;
                heightmap.put(key, topY);
            }
        }
        return heightmap;
    }

    /**
     * Converts local chunk coordinates to world coordinates.
     *
     * @param chunkX chunk X coordinate
     * @param chunkZ chunk Z coordinate
     * @param localX local X coordinate within chunk (0-15)
     * @param localZ local Z coordinate within chunk (0-15)
     * @param localY Y coordinate (same in both local and world)
     * @return array [worldX, worldY, worldZ]
     */
    public static int[] localToWorldCoords(int chunkX, int chunkZ, int localX, int localZ, int localY) {
        int worldX = chunkX * 16 + localX;
        int worldZ = chunkZ * 16 + localZ;
        return new int[]{worldX, localY, worldZ};
    }
    
    public static int[] worldToLocalCoords(int[] pos) {
    	int chunkPosX = pos[0] >= 0 ? pos[0] % 16 : 15 + (pos[0] % -16);
    	int chunkPosY = pos[1] >= 0 ? pos[1] % 16 : 15 + (pos[1] % -16);
    	int chunkPosZ = pos[2] >= 0 ? pos[2] % 16 : 15 + (pos[2] % -16);
    	return new int[]{chunkPosX, chunkPosY, chunkPosZ};
    }

}
