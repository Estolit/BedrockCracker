package com.cracker.design;

import java.util.List;

import com.cracker.minecraft.MinecraftVersion;

public record DesignEntry(String name, List<MinecraftVersion> compatibleVersions, int defaultDelay,
                          int instantLineCalls) {

}