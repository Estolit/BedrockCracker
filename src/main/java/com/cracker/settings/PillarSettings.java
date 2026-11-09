package com.cracker.settings;

import com.cracker.minecraft.BlockPos;

public record PillarSettings(

    BlockPos bedrockPos,

    boolean forceWidth,

    int pillarWidth,
    int endstoneHeight

) {

}
