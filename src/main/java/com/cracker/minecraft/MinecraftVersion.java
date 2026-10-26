package com.cracker.minecraft;

public enum MinecraftVersion {

  V1_5("1.5.1-1.5.2", false, false, false, false),
  V1_6("1.6.1-1.6.4", false, false, false, false),
  V1_7_ONE("1.7.2", false, false, false, false),
  V1_7_TWO("1.7.4", false, true, false, false),
  V1_7_THREE("1.7.5-1.7.10", false, true, false, false),
  V1_8("1.8-1.8.9", false, true, true, true);

  private final String display;
  private final boolean advancedHeightmap;
  private final boolean dynamicTickingRange;
  private final boolean increasedRenderDistance;
  private final boolean newOres;

  MinecraftVersion(String display, boolean advancedHeightmap, boolean dynamicTickingRange, boolean increasedRenderDistance, boolean newOres) {
    this.display = display;
    this.advancedHeightmap = advancedHeightmap;
    this.dynamicTickingRange = dynamicTickingRange;
    this.increasedRenderDistance = increasedRenderDistance;
    this.newOres = newOres;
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
  
  public boolean hasNewOres() {
	return newOres;
  }

  @Override
  public String toString() {
    return display;
  }
}