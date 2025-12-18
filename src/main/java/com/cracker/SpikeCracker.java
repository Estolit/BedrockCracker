package com.cracker;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;

import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;


public class SpikeCracker {
    private static final long MULTIPLIER = 0x5DEECE66DL;
//
//    static void main(String[] args) {
//        SwingUtilities.invokeLater(SpikeCracker::createAndShowGUI);
//    }
//
//    private static void createAndShowGUI() {
//        JFrame frame = new JFrame("End Spike Seed Finder");
//        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        frame.setLayout(new BorderLayout());
//
//
//        JPanel inputPanel = new JPanel(new GridLayout(1, 5, 5, 5));
//
//// Single fields, not lists
//        JTextField xField = new JTextField();
//        JTextField zField = new JTextField();
//        JTextField yField = new JTextField();
//        JTextField heightField = new JTextField();
//        JTextField radiusField = new JTextField();
//
//// Labels + fields
//        inputPanel.add(new JLabel("Bedrock: X:"));
//        inputPanel.add(xField);
//
//        inputPanel.add(new JLabel("Y:"));
//        inputPanel.add(yField);
//
//        inputPanel.add(new JLabel("Z:"));
//        inputPanel.add(zField);
//
//        inputPanel.add(new JLabel("Pillar Base:"));
//        inputPanel.add(heightField);
//
//        inputPanel.add(new JLabel("Radius:"));
//        inputPanel.add(radiusField);
//
//        JButton crackButton = new JButton("Find Seed");
//        JLabel resultLabel = new JLabel("Result: ");
//
//        crackButton.addActionListener(e -> {
//            try {
//
//
//                int x = Integer.parseInt(xField.getText());
//                int y = Integer.parseInt(yField.getText());
//                int z = Integer.parseInt(zField.getText());
//                int height = y - Integer.parseInt(heightField.getText());
//                int radius = Integer.parseInt(radiusField.getText());
//
//                System.out.println("x:" + x + "y1" + y + " z:" + z +  "base" + height + " radius:" + radius);
//
//                SpikeData spike = new SpikeData(x, z, y, height, radius);
//
//                long seed = crackEndSpikeSeed(spike);
//                resultLabel.setText("Cracked seed: " + seed + "L");
//            } catch (NumberFormatException ex) {
//                JOptionPane.showMessageDialog(frame, "Please enter valid numbers for all spike fields.", "Error", JOptionPane.ERROR_MESSAGE);
//            } catch (RuntimeException ex) {
//                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
//            }
//        });
//
//        frame.add(inputPanel, BorderLayout.CENTER);
//        frame.add(crackButton, BorderLayout.SOUTH);
//        frame.add(resultLabel, BorderLayout.NORTH);
//
//        frame.pack();
//        frame.setLocationRelativeTo(null);
//        frame.setVisible(true);
//    }

    /**
     * Reverse-engineers the seed using the logic of WorldGenSpikes/BiomeEndDecorator.
     */
    static java.util.stream.LongStream crackEndSpikeSeed(SpikeData spike) {



        DynamicProgram dp = DynamicProgram.create(LCG.JAVA);

        {//from ChunkProviderSettings.java and BiomeDecorator.java
         int dirtSize = 33;
         int dirtCount = 10;
         int dirtMinHeight = 0;
         int dirtMaxHeight = 256;
         int gravelSize = 33;
         int gravelCount = 8;
         int gravelMinHeight = 0;
         int gravelMaxHeight = 256;
         int graniteSize = 33;
         int graniteCount = 10;
         int graniteMinHeight = 0;
         int graniteMaxHeight = 80;
         int dioriteSize = 33;
         int dioriteCount = 10;
         int dioriteMinHeight = 0;
         int dioriteMaxHeight = 80;
         int andesiteSize = 33;
         int andesiteCount = 10;
         int andesiteMinHeight = 0;
         int andesiteMaxHeight = 80;
         int coalSize = 17;
         int coalCount = 20;
         int coalMinHeight = 0;
         int coalMaxHeight = 128;
         int ironSize = 9;
         int ironCount = 20;
         int ironMinHeight = 0;
         int ironMaxHeight = 64;
         int goldSize = 9;
         int goldCount = 2;
         int goldMinHeight = 0;
         int goldMaxHeight = 32;
         int redstoneSize = 8;
         int redstoneCount = 8;
         int redstoneMinHeight = 0;
         int redstoneMaxHeight = 16;
         int diamondSize = 8;
         int diamondCount = 1;
         int diamondMinHeight = 0;
         int diamondMaxHeight = 16;
         int lapisSize = 7;
         int lapisCount = 1;
         int lapisSpread = 16;

        // --- Dirt ---
        for (int i = 0; i < dirtCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(dirtMaxHeight - dirtMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < dirtSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Gravel ---
        for (int i = 0; i < gravelCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(gravelMaxHeight - gravelMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < gravelSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Granite ---
        for (int i = 0; i < graniteCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(graniteMaxHeight - graniteMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < graniteSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Diorite ---
        for (int i = 0; i < dioriteCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(dioriteMaxHeight - dioriteMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < dioriteSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Andesite ---
        for (int i = 0; i < andesiteCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(andesiteMaxHeight - andesiteMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < andesiteSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Coal ---
        for (int i = 0; i < coalCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(coalMaxHeight - coalMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < coalSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Iron ---
        for (int i = 0; i < ironCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(ironMaxHeight - ironMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < ironSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Gold ---
        for (int i = 0; i < goldCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(goldMaxHeight - goldMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < goldSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Redstone ---
        for (int i = 0; i < redstoneCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(redstoneMaxHeight - redstoneMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < redstoneSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Diamond ---
        for (int i = 0; i < diamondCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(diamondMaxHeight - diamondMinHeight).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < diamondSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }

// --- Lapis (special case: genStandardOre2) ---
        for (int i = 0; i < lapisCount; i++) {
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextInt(lapisSpread).getNumCalls());
            dp.skip(JavaCalls.nextInt(lapisSpread).getNumCalls());
            dp.skip(JavaCalls.nextInt(16).getNumCalls());
            dp.skip(JavaCalls.nextFloat().getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            dp.skip(JavaCalls.nextInt(3).getNumCalls());
            for(int l = 0; l < lapisSize; ++l) {
                dp.skip(JavaCalls.nextDouble().getNumCalls());
            }
        }/**/}



        dp.add(JavaCalls.nextInt(5).equalTo(0));
        dp.add(JavaCalls.nextInt(16).equalTo(spike.x - 8));
        dp.add(JavaCalls.nextInt(16).equalTo(spike.z - 8));
        dp.add(JavaCalls.nextInt(32).equalTo(spike.height - 6));
        dp.add(JavaCalls.nextInt(4).equalTo(spike.radius - 1));

        // Optionally, add additional calls for entity orientation/bedrock if needed
        return dp.reverse();
//                .limit(30)
//                .peek(internalSeed -> {
//                    long javaSeed = (internalSeed ^ MULTIPLIER);
//                    System.out.printf("Internal seed: %d -> Java seed: %dL%n", internalSeed, javaSeed);
//                })
//                .findFirst()
//                .orElseThrow(() -> new RuntimeException("No seed found"));
    }


    static class SpikeData {
        int x, y, z, height, radius;
        public SpikeData(int x, int y, int z, int height, int radius) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.height = height;
            this.radius = radius;
        }
    }
}