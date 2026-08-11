package com.cracker.minecraft;

import java.io.IOException;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

public class ChunkPos {

  final int x;
  final int z;

  @JsonCreator
  public ChunkPos(@JsonProperty("x") int x, @JsonProperty("z") int z) {
    this.x = x;
    this.z = z;
  }

  public int getX() {
    return x;
  }

  public int getZ() {
    return z;
  }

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
      ChunkPos chunkPos = (ChunkPos) object;
      return this.x == chunkPos.x && this.z == chunkPos.z;
    }
    return false;
  }

  public static class KeySerializer extends JsonSerializer<ChunkPos> {

	@Override
	public void serialize(ChunkPos value, JsonGenerator gen, SerializerProvider serializers) throws IOException {

	  gen.writeFieldName(value.getX() + "," + value.getZ());
	}
  }

  public static class KeyDeserializer extends com.fasterxml.jackson.databind.KeyDeserializer {

	@Override
    public ChunkPos deserializeKey(String key, DeserializationContext ctxt) throws IOException {

      String[] parts = key.split(",");

      if (parts.length != 2) {
          throw new IOException("Invalid ChunkPos: " + key);
      }

      return new ChunkPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }
  }
}
