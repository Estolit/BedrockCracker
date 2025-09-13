package com.cracker;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Hopper Seed Cracker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        // Outer padding
        frame.getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Hopper input panel
        JPanel hopperPanel = new JPanel(new GridLayout(8, 4, 8, 8));
        hopperPanel.setBorder(BorderFactory.createTitledBorder("Hopper Readings"));
        List<JTextField> fields = new ArrayList<>();

        for (int i = 0; i < 16; i++) {
            hopperPanel.add(new JLabel("Hopper " + (i + 1) + ":"));
            JTextField field = new JTextField();
            fields.add(field);
            hopperPanel.add(field);
        }

        // Extra parameters input panel
        JPanel gameticksPanel = new JPanel(new BorderLayout(5, 5));
        gameticksPanel.setBorder(BorderFactory.createTitledBorder("Extra Parameters"));
        JLabel gameticksLabel = new JLabel("Gameticks (Cracking → End Pillar): ");
        JTextField gameticksField = new JTextField();
        gameticksPanel.add(gameticksLabel, BorderLayout.WEST);
        gameticksPanel.add(gameticksField, BorderLayout.CENTER);

        // Cracked seed label
        JLabel crackedLabel = new JLabel("Cracked seed: ");
        crackedLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // Crack button
        JButton crackButton = new JButton("Crack Seed");
        crackButton.setFocusPainted(false);
        crackButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        crackButton.addActionListener(e -> {
            try {
                List<Integer> hopperReadings = new ArrayList<>();
                for (JTextField field : fields) {
                    hopperReadings.add(Integer.valueOf(field.getText()));
                }
                int gameticks = Integer.parseInt(gameticksField.getText().trim());

                long seed = crackHopperSeed(hopperReadings);
                Random random = new Random();
                long expectedseed = Simulation.Simulate(random, seed, gameticks);
                System.out.println("Expected Seed:" + expectedseed);
                crackedLabel.setText("Cracked seed:" + Long.toString(seed).toUpperCase());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter valid integers for hopper readings and number of gameticks.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame,
                        ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Layout: inputs in center, button at bottom, result on top
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(hopperPanel, BorderLayout.CENTER);
        centerPanel.add(gameticksPanel, BorderLayout.SOUTH);

        frame.add(crackedLabel, BorderLayout.NORTH);
        frame.add(centerPanel, BorderLayout.CENTER);
        frame.add(crackButton, BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    static long crackHopperSeed(List<Integer> hopperReadings) {
        if (hopperReadings.size() != 16) {
            throw new IllegalArgumentException("Must provide exactly 16 hopper readings");
        }

        DynamicProgram dp = DynamicProgram.create(LCG.JAVA);

        for (int reading : hopperReadings) {
            dp.add(JavaCalls.nextInt(16).equalTo(reading));
        }

        return dp.reverse().findFirst().orElseThrow(() -> new RuntimeException("No seed found"));
    }
}
