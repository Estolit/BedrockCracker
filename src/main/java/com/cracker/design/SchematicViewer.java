package com.cracker.design;

import javax.swing.*;

import com.cracker.design.Schematic.SchematicData;

import java.awt.*;

public class SchematicViewer extends JFrame {

    private static final long serialVersionUID = 1L;

	public SchematicViewer(SchematicData schematic) {
        setTitle("Schematic Viewer");
        setSize(800, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(new SchematicPanel(schematic));

        setVisible(true);
    }

    private static class SchematicPanel extends JPanel {

        private static final long serialVersionUID = 1L;
		private final SchematicData schematic;

        public SchematicPanel(SchematicData schematic) {
            this.schematic = schematic;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int width = schematic.width();
            int length = schematic.length();
            int height = schematic.height();

            int cellSize = Math.min(getWidth() / width, getHeight() / length);

            for (int x = 0; x < width; x++) {
                for (int z = 0; z < length; z++) {

                    int topBlock = 0;

                    for (int y = height - 1; y >= 0; y--) {
                        int id = schematic.getBlockId(x, y, z);
                        if (id != 0) {
                            topBlock = id;
                            break;
                        }
                    }
                    
                    int offsetX = (getWidth() - width * cellSize) / 2;
                    int offsetZ = (getHeight() - length * cellSize) / 2;

                    g.setColor(getColorForBlock(topBlock));
                    g.fillRect(
                            offsetX + x * cellSize,
                            offsetZ + z * cellSize,
                            cellSize,
                            cellSize
                    );
                }
            }
        }
        
        /*
         * Color assignment.
         * 
         * The method below will 
         */

        private Color getColorForBlock(int id) {

            if (id == 0) { // Air
                return new Color(240, 240, 240);
            }

            int r = (id * 73) % 256;
            int g = (id * 151) % 256;
            int b = (id * 199) % 256;

            return new Color(r, g, b);
        }
    }
}
