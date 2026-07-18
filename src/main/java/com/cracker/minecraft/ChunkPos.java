package com.cracker.minecraft;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ChunkPos {
	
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
