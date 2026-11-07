package com.cracker.minecraft;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonFormat(shape = JsonFormat.Shape.ARRAY)
public class BlockPos {

  @FunctionalInterface
  public interface Hasher {
    int hash(int x, int y, int z);
  }

  public final int x;
  public final int y;
  public final int z;
  
  private static MinecraftVersion version;
  
  public static void setVersion(MinecraftVersion v) {
	version = v;
  }

  public BlockPos(@JsonProperty("x") int x, @JsonProperty("y") int y, @JsonProperty("z") int z) {
    this.x = x;
    this.y = y;
    this.z = z;
  }

  @Override
  public int hashCode() {
	return version.hash(x, y, z);
  }

  @Override
  public boolean equals(Object object) {
    	
    if (object instanceof BlockPos) {
      BlockPos vec3i = (BlockPos)object;
      return vec3i.x == this.x && vec3i.y == this.y && vec3i.z == this.z;
    }
    return false;
  }
}