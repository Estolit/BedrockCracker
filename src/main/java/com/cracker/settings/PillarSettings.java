package com.cracker.settings;

import com.cracker.util.Vec3i;

public record PillarSettings(

    Vec3i bedrockPos,

    boolean forceWidth,

    int pillarWidth,
    int endstoneHeight

) {

}
