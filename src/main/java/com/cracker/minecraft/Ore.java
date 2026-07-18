package com.cracker.minecraft;

public enum Ore {

    OLD_DIRT(33, 20, 0, 256),
    OLD_GRAVEL(33, 10, 0, 256),
    NEW_DIRT(33, 10, 0, 256),
    NEW_GRAVEL(33, 8, 0, 256),
    GRANITE(33, 10, 0, 80),
    DIORITE(33, 10, 0, 80),
    ANDESITE(33, 10, 0, 80),
    COAL(17, 20, 0, 128),
    IRON(9, 20, 0, 64),
    GOLD(9, 2, 0, 32),
    REDSTONE(8, 8, 0, 16),
    DIAMOND(8, 1, 0, 16),
    LAPIS(7, 1, 0, 16);

    private final int size;
    private final int count;
    private final int minHeight;
    private final int maxHeight;

    Ore(int size, int count, int minHeight, int maxHeight) {
    	
        this.size = size;
        this.count = count;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
    }

    public int size() {
    	return size;
    }
    
    public int count() {
    	return count;
    }
    
    public int minHeight() {
    	return minHeight;
    }
    
    public int maxHeight() {
    	return maxHeight;
    }
}