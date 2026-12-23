package com.cracker.gui.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import com.cracker.minecraft.Minecraft;
import com.cracker.schematic.Schematic.SchematicData;
import com.cracker.util.MapColors;

@SuppressWarnings("serial")
public class SchematicRender extends JPanel {

    private static final int AREA_SIDE_LENGTH = 240;

    private boolean schematicLoaded;
    private SchematicData schematic;

    public void loadSchematic(SchematicData schematic) {
        this.schematicLoaded = true;
        this.schematic = schematic;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        double scale = Math.min((getWidth() - 1) / (double) AREA_SIDE_LENGTH, (getHeight() - 1) / (double) AREA_SIDE_LENGTH);

        g2.translate((getWidth() - AREA_SIDE_LENGTH * scale) / 2.0, (getHeight() - AREA_SIDE_LENGTH * scale) / 2.0);

        g2.scale(scale, scale);

        if (schematicLoaded) paintSchematic(g2);

        paintGrid(g2);

        g2.dispose();
    }
    
    /*
     * Paint a 15x15 chunk grid.
     * 
     * The method below will simply paint the 15x15 chunk grid.
     */

    private void paintGrid(Graphics g) {

        g.setColor(Color.BLACK);

        for (int x = 0; x <= AREA_SIDE_LENGTH; x += Minecraft.CHUNK_SIDE_LENGTH) {
            g.drawLine(x, 0, x, AREA_SIDE_LENGTH);
        }

        for (int z = 0; z <= AREA_SIDE_LENGTH; z += Minecraft.CHUNK_SIDE_LENGTH) {
            g.drawLine(0, z, AREA_SIDE_LENGTH, z);
        }
    }
    
    /*
     * Paint chunks with color.
     * 
     * This method will assign a different color to the chunks, depending on the amount of generated sub-chunks.
     */

    private void paintChunk(Graphics g, int x, int maxY, int z) {

        int sectionTop = maxY | (Minecraft.CHUNK_SIDE_LENGTH - 1);

        g.setColor(getColorForHeight(sectionTop));
        g.fillRect(x, z, Minecraft.CHUNK_SIDE_LENGTH, Minecraft.CHUNK_SIDE_LENGTH);
    }
    
    /*
     * Paint the schematic.
     * 
     * This method will paint the top view of the provided schematic. 
     * It will assign every block ID a different color.
     * The way the area is looped through is very similar to the one in the DesignBuilder class, as this method will call paintChunk and provide a max height value.
     */

    private void paintSchematic(Graphics g) {

        for (int chunkPosX = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX++) {
        	for (int chunkPosZ = -Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ <= Minecraft.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ++) {

                int maxY = -1;

                int worldPosX = (chunkPosX + Minecraft.MAX_SPAWNING_CHUNK_DISTANCE) * Minecraft.CHUNK_SIDE_LENGTH;
                int worldPosZ = (chunkPosZ + Minecraft.MAX_SPAWNING_CHUNK_DISTANCE) * Minecraft.CHUNK_SIDE_LENGTH;
                
                int[][] heightmap = new int[Minecraft.CHUNK_SIDE_LENGTH][Minecraft.CHUNK_SIDE_LENGTH];

                for (int dx = 0; dx < Minecraft.CHUNK_SIDE_LENGTH; dx++) {
                    for (int dz = 0; dz < Minecraft.CHUNK_SIDE_LENGTH; dz++) {
                    	
                        int x = worldPosX + dx;
                        int z = worldPosZ + dz;
                        
                    	heightmap[dx][dz] = getHeightAt(x, z);
                        
                        maxY = Math.max(maxY, heightmap[dx][dz]);
                    }
                }
                
                if (maxY >= 0) paintChunk(g, worldPosX, maxY, worldPosZ);
                
                for (int dx = 0; dx < Minecraft.CHUNK_SIDE_LENGTH; dx++) {
                    for (int dz = 0; dz < Minecraft.CHUNK_SIDE_LENGTH; dz++) {

                        int x = worldPosX + dx;
                        int z = worldPosZ + dz;
                        int y = heightmap[dx][dz];

                        if (y < 0) continue;

                        int blockID = schematic.getBlockId(x, y, z);
                        int blockData = schematic.getBlockData(x, y, z);

                        if (blockID == 0) continue;

                        g.setColor(MapColors.getColor(blockID, blockData));
                        g.fillRect(x, z, 1, 1);
                    }
                }
            }
        }
    }

    private int getHeightAt(int x, int z) {

        for (int y = schematic.height() - 1; y >= 0; y--) {
        	
            if (schematic.getBlockId(x, y, z) != 0) return y;
        }

        return -1;
    }

    private Color getColorForHeight(int sectionTop) {

        float hue = (1.0f - sectionTop / 14.0f) * 0.66f;

        Color color = Color.getHSBColor(hue, 1.0f, 1.0f);

        return new Color(color.getRed(), color.getGreen(), color.getBlue(), 30);
    }
}