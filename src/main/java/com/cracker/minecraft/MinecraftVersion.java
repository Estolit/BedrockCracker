package com.cracker.minecraft;

import java.util.List;

import com.cracker.minecraft.BlockPos.Hasher;;

public enum MinecraftVersion {

  v1_5_1_to_1_5_2("1.5.1-1.5.2", false, false, false, (x, y, z) -> x * 8976890 + y * 981131 + z, List.of(Ore.OLDER_DIRT, Ore.OLDER_GRAVEL, Ore.COAL, Ore.IRON, Ore.GOLD, Ore.REDSTONE, Ore.DIAMOND, Ore.LAPIS)),
  v1_6_1_to_1_6_4("1.6.1-1.6.4", false, false, false, (x, y, z) -> x * 8976890 + y * 981131 + z, List.of(Ore.OLDER_DIRT, Ore.OLDER_GRAVEL, Ore.COAL, Ore.IRON, Ore.GOLD, Ore.REDSTONE, Ore.DIAMOND, Ore.LAPIS)),
  v1_7_2("1.7.2", false, false, false, (x, y, z) -> x * 8976890 + y * 981131 + z, List.of(Ore.OLD_DIRT, Ore.OLD_GRAVEL, Ore.COAL, Ore.IRON, Ore.GOLD, Ore.REDSTONE, Ore.DIAMOND, Ore.LAPIS)),
  v1_7_4("1.7.4", false, true, false, (x, y, z) -> x * 8976890 + y * 981131 + z, List.of(Ore.OLD_DIRT, Ore.OLD_GRAVEL, Ore.COAL, Ore.IRON, Ore.GOLD, Ore.REDSTONE, Ore.DIAMOND, Ore.LAPIS)),
  v1_7_5_to_1_7_5("1.7.5-1.7.10", false, true, false, (x, y, z) -> x * 8976890 + y * 981131 + z, List.of(Ore.OLD_DIRT, Ore.OLD_GRAVEL, Ore.COAL, Ore.IRON, Ore.GOLD, Ore.REDSTONE, Ore.DIAMOND, Ore.LAPIS)),
  v1_8_to_1_8_9("1.8-1.8.9", false, true, true, (x, y, z) -> (y + z * 31) * 31 + x, List.of(Ore.NEW_DIRT, Ore.NEW_GRAVEL, Ore.GRANITE, Ore.DIORITE, Ore.ANDESITE, Ore.COAL, Ore.IRON, Ore.GOLD, Ore.REDSTONE, Ore.DIAMOND, Ore.LAPIS));

  private final String display;
  private final boolean advancedHeightmap;
  private final boolean dynamicTickingRange;
  private final boolean increasedRenderDistance;
  private final Hasher hasher;
  private final List<Ore> oreList;

  MinecraftVersion(String display, boolean advancedHeightmap, boolean dynamicTickingRange, boolean increasedRenderDistance, Hasher hasher, List<Ore> oreList) {
    this.display = display;
    this.advancedHeightmap = advancedHeightmap;
    this.dynamicTickingRange = dynamicTickingRange;
    this.increasedRenderDistance = increasedRenderDistance;
    this.hasher = hasher;
    this.oreList = oreList;
  }

  public String display() {
    return display;
  }

  public boolean hasAdvancedHeightmap() {
	return advancedHeightmap;
  }
  
  public boolean hasDynamicTickingRange() {
	return dynamicTickingRange;
  }
  
  public boolean hasIncreasedRenderDistance() {
	return increasedRenderDistance;
  }
  
  public int hash(int x, int y, int z) {
	return hasher.hash(x, y, z);
  }
  
  public List<Ore> oreList() {
	return oreList;
  }

  @Override
  public String toString() {
    return display;
  }
}