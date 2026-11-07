package com.cracker.minecraft;

public class Ore {

  private final int size;
  private final int count;
  private final int minHeight;
  private final int maxHeight;
  private Type type;
  
  public enum Type {
	DEFAULT,
	LAPIS
  }

  public static final Ore OLDER_DIRT = new Ore(33, 20, 0, 128, Type.DEFAULT);
  public static final Ore OLDER_GRAVEL = new Ore(33, 10, 0, 128, Type.DEFAULT);
  public static final Ore OLD_DIRT = new Ore(33, 20, 0, 256, Type.DEFAULT);
  public static final Ore OLD_GRAVEL = new Ore(33, 10, 0, 256, Type.DEFAULT);
  public static final Ore NEW_DIRT = new Ore(33, 10, 0, 256, Type.DEFAULT);
  public static final Ore NEW_GRAVEL = new Ore(33, 8, 0, 256, Type.DEFAULT);
  public static final Ore GRANITE = new Ore(33, 10, 0, 80, Type.DEFAULT);
  public static final Ore DIORITE = new Ore(33, 10, 0, 80, Type.DEFAULT);
  public static final Ore ANDESITE = new Ore(33, 10, 0, 80, Type.DEFAULT);
  public static final Ore COAL = new Ore(17, 20, 0, 128, Type.DEFAULT);
  public static final Ore IRON = new Ore(9, 20, 0, 64, Type.DEFAULT);
  public static final Ore GOLD = new Ore(9, 2, 0, 32, Type.DEFAULT);
  public static final Ore REDSTONE = new Ore(8, 8, 0, 16, Type.DEFAULT);
  public static final Ore DIAMOND = new Ore(8, 1, 0, 16, Type.DEFAULT);
  public static final Ore LAPIS = new Ore(7, 1, 0, 16, Type.LAPIS);

  Ore(int size, int count, int minHeight, int maxHeight, Type type) {

    this.size = size;
    this.count = count;
    this.minHeight = minHeight;
    this.maxHeight = maxHeight;
    this.type = type;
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
  
  public Type type() {
	return type;
  }
}