package com.cracker.profiles;

import java.util.List;

import com.cracker.minecraft.BlockPos;
import com.cracker.settings.Settings;

public record Profile(
	
    String name,
    
    Settings settings,
    
    List<BlockPos> hopperCoordinates

) {

}
