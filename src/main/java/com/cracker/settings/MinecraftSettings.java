package com.cracker.settings;

import com.cracker.minecraft.MinecraftVersion;

public record MinecraftSettings(

    MinecraftVersion version,

    int playerNumber,
    int renderDistance

) {

}
