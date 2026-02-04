package com.cracker;

import java.util.List;
import java.util.Map;


public class Designs {
    public static int[] customControlledPlayerCoords = new int[]{8, 0, 8};
    public static int[] customExtraPlayerCoords = new int[]{12, 0, 12};
    public static final List<Map<String, Object>> designs = List.of(
            Map.of(
                    "name", "standard",
                    "versions", List.of("1.5", "1.6", "1.7", "1.8"),
                    "savestate", true,
                    "controllingPlayerCoords", new int[]{8, 2, 0},
                    "extraPlayersCoords", new int[]{7, 2, 0}
            ),
            Map.of(
                    "name", "kobra",
                    "versions", List.of("1.5", "1.6", "1.7"),
                    "savestate", false,
                    "controllingPlayerCoords", new int[]{8, 2, 0},
                    "extraPlayersCoords", new int[]{7, 5, 0}
            ),
            Map.of(
                    "name", "flying machine",
                    "versions", List.of("1.8"),
                    "savestate", false,
                    "controllingPlayerCoords", new int[]{8, 2, 0},
                    "extraPlayersCoords", new int[]{7, 8, 0}
            ),
            Map.of(
                    "name", "custom",
                    "versions", List.of("1.5", "1.6", "1.7", "1.8"),
                    "controllingPlayerCoords", Designs.customControlledPlayerCoords,
                    "extraPlayersCoords", Designs.customExtraPlayerCoords

            )
    );

}
