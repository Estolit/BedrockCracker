package com.cracker;

import java.util.List;

import com.cracker.Heightmap.HeightMap;

public class Settings {
    //public access stuff
    public static String design = "standard";
    public static int renderDistance = 10;
    public static int numPlayers = 1;
    public static Boolean multiplayer = true;
    public static String gameVersion = "1.8";
    public static List<String> mobSwitches = List.of("Hostile","Passive");
    public static int[] playerChunk = {20, 20};
    public static SchematicLoader.SchematicData schematic;
    public static HeightMap heightMap;
}
