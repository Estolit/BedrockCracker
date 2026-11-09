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
  
  private MinecraftVersion version;
  private boolean customHash = false;
  
  public void setVersion(MinecraftVersion version) {
	this.version = version;
	this.customHash = true;
  }

  public BlockPos(@JsonProperty("x") int x, @JsonProperty("y") int y, @JsonProperty("z") int z) {
    this.x = x;
    this.y = y;
    this.z = z;
  }

  @Override
  public int hashCode() {
	return customHash ? version.hash(x, y, z) : java.util.Objects.hash(x, y, z);
  }

  @Override
  public boolean equals(Object object) {
    	
    if (object instanceof BlockPos) {
      BlockPos blockPos = (BlockPos)object;
      return blockPos.x == this.x && blockPos.y == this.y && blockPos.z == this.z;
    }
    return false;
  }
}