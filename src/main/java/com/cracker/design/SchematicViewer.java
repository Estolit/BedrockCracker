package com.cracker.design;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import com.cracker.design.Schematic.SchematicData;
import com.cracker.manipulation.Simulation;

@SuppressWarnings("serial")
public class SchematicViewer extends JPanel {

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

        double scale = Math.min(
                getWidth() / (double) AREA_SIDE_LENGTH,
                getHeight() / (double) AREA_SIDE_LENGTH);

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

        for (int x = 0; x <= AREA_SIDE_LENGTH; x += Simulation.CHUNK_SIDE_LENGTH) {
            g.drawLine(x, 0, x, AREA_SIDE_LENGTH);
        }

        for (int z = 0; z <= AREA_SIDE_LENGTH; z += Simulation.CHUNK_SIDE_LENGTH) {
            g.drawLine(0, z, AREA_SIDE_LENGTH, z);
        }
    }
    
    /*
     * Paint chunks with color.
     * 
     * This method will assign a different color to the chunks, depending on the amount of generated sub-chunks.
     */

    private void paintChunk(Graphics g, int x, int maxY, int z) {

        int sectionTop = maxY | (Simulation.CHUNK_SIDE_LENGTH - 1);

        g.setColor(getColorForHeight(sectionTop));
        g.fillRect(x, z, Simulation.CHUNK_SIDE_LENGTH, Simulation.CHUNK_SIDE_LENGTH);
    }
    
    /*
     * Paint the schematic.
     * 
     * This method will paint the top view of the provided schematic. 
     * It will assign every block ID a different color.
     * The way the area is looped through is very similar to the one in the DesignBuilder class, as this method will call paintChunk and provide a max height value.
     */

    private void paintSchematic(Graphics g) {

        for (int chunkPosX = -Simulation.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX <= Simulation.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosX++) {
        	for (int chunkPosZ = -Simulation.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ <= Simulation.MAX_SPAWNING_CHUNK_DISTANCE; chunkPosZ++) {

                int maxY = -1;

                int worldPosX = (chunkPosX + Simulation.MAX_SPAWNING_CHUNK_DISTANCE) * Simulation.CHUNK_SIDE_LENGTH;

                int worldPosZ = (chunkPosZ + Simulation.MAX_SPAWNING_CHUNK_DISTANCE) * Simulation.CHUNK_SIDE_LENGTH;

                for (int dx = 0; dx < Simulation.CHUNK_SIDE_LENGTH; dx++) {
                    for (int dz = 0; dz < Simulation.CHUNK_SIDE_LENGTH; dz++) {

                        int x = worldPosX + dx;
                        int z = worldPosZ + dz;

                        int y = getHeightAt(x, z);

                        if (y < 0) continue;

                        maxY = Math.max(maxY, y);

                        int blockID = schematic.getBlockId(x, y, z);

                        if (blockID == 0) continue;

                        g.setColor(getColorForBlock(blockID));
                        g.fillRect(x, z, 1, 1);
                    }
                }

                if (maxY >= 0) paintChunk(g, worldPosX, maxY, worldPosZ);
            }
        }
    }

    private int getHeightAt(int x, int z) {

        for (int y = schematic.height() - 1; y >= 0; y--) {
        	
            if (schematic.getBlockId(x, y, z) != 0) return y;
        }

        return -1;
    }

    private Color getColorForBlock(int id) {

        int r = (id * 73) % 256;
        int g = (id * 151) % 256;
        int b = (id * 199) % 256;

        return new Color(r, g, b);
    }

    private Color getColorForHeight(int sectionTop) {

        float hue = (1.0f - sectionTop / 14.0f) * 0.66f;

        Color color = Color.getHSBColor(hue, 1.0f, 1.0f);

        return new Color(color.getRed(), color.getGreen(), color.getBlue(), 30);
    }
}