package com.cracker.minecraft;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonFormat(shape = JsonFormat.Shape.ARRAY)
public class BlockPos {

  public final int x;
  public final int y;
  public final int z;

  public BlockPos(@JsonProperty("x") int x, @JsonProperty("y") int y, @JsonProperty("z") int z) {
    this.x = x;
    this.y = y;
    this.z = z;
  }

  @Override
  public int hashCode() {
    return this.x * 8976890 + this.y * 981131 + this.z; //1.5-1.7
    //return (this.y + this.z * 31) * 31 + this.x; //1.8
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