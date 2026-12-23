package com.cracker.settings;

import java.util.List;

import com.cracker.minecraft.BlockPos;

public record ReversalSettings(

   Boolean useCoordinates,
   Integer tileEntities,
   List<BlockPos> hopperCoordinates

) {

}
