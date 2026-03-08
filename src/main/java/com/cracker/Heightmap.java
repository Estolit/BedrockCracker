package com.cracker;

import com.seedfinding.latticg.util.Rand;

public class Heightmap {
	
	static SchematicLoader.SchematicData sf = Settings.schematic;

    static int width = sf.width();
    static int height = sf.height();
    static int length = sf.length();
    
    public static final class HeightMap {
    	
        public static int sectionBase;
        public static int[][] heightmap = new int[width][length];
        
        public HeightMap() {
            int maxHeight = 0;

            for (int dx = 0; dx < width; dx++) {
                for (int dz = 0; dz < length; dz++) {

                    int topY = -1;
                    for (int y = height - 1; y >= 0; y--) {
                        if (sf.getBlockId(dx, y, dz) != 0) {
                            topY = y;
                            break;
                        }
                    }
                    heightmap[dx][dz] = topY;
                    if (maxHeight < topY) {
                        maxHeight = topY;
                    }
                }
            }
            sectionBase = Math.floorDiv(maxHeight, 16) * 16;
        }
    }

    public static int getHeight(int x, int z, int ChunkX, int ChunkZ, int originY, String version, Rand random) {
        
    	

        int lx = x & 15;
        int lz = z & 15;
        
        int y;
        
        if (HeightMap.heightmap == null) {
            y = random.nextInt(128);
        } else if (version.equals("1.8")) {

            int surfaceY = HeightMap.heightmap[lx][lz];

            int bound = Math.max(surfaceY + 1, 16);

            y = random.nextInt(bound);

        } else { // 1.7
        	
            int highestSectionTop = 1; // TODO
            
            int bound = highestSectionTop + 16 - 1;
            
            y = random.nextInt(bound);
        }
        
        return y;
    }
}
