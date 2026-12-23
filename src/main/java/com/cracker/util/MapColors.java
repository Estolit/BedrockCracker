package com.cracker.util;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class MapColors {

    private static final Properties COLORS = loadColors();

    private static Properties loadColors() {
        Properties properties = new Properties();

        try {
        	InputStream input = MapColors.class.getResourceAsStream("/colors/minecraft-map-colors.properties");

            if (input == null) throw new IllegalStateException(
                    "Could not find minecraft-map-colors.properties"
                );

            properties.load(input);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }

        return properties;
    }

    public static Color getColor(int blockId, int metadata, int brightness) {
        metadata &= 0x0F;

        if (blockId == 43 || blockId == 44 || blockId == 125 || blockId == 126) metadata &= 0x07;

        String mapColor = COLORS.getProperty("block." + blockId + "." + metadata);

        if (mapColor == null) mapColor = COLORS.getProperty("block." + blockId + ".*");

        if (mapColor == null) mapColor = "11";

        String hex = COLORS.getProperty("palette." + mapColor, "707070");

        int rgb = Integer.parseInt(hex, 16);

        if (brightness < 0 || brightness > 3) brightness = 1;

        int multiplier = Integer.parseInt(COLORS.getProperty("brightness." + brightness, "220"));

        int r = ((rgb >> 16) & 0xFF) * multiplier / 255;
        int g = ((rgb >> 8) & 0xFF) * multiplier / 255;
        int b = (rgb & 0xFF) * multiplier / 255;

        return new Color(r, g, b);
    }

    public static Color getColor(int blockId, int metadata) {
        return getColor(blockId, metadata, 1);
    }
}