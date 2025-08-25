package com.cracker;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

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
        frame.setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(10, 2, 5, 5));
        List<JTextField> fields = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            inputPanel.add(new JLabel("Hopper " + (i + 1) + ":"));
            JTextField field = new JTextField();
            fields.add(field);
            inputPanel.add(field);
        }

        JButton crackButton = new JButton("Crack Seed");
        JLabel resultLabel = new JLabel("Result: ");

        crackButton.addActionListener(e -> {
            try {
                List<Integer> hopperReadings = new ArrayList<>();
                for (JTextField field : fields) {
                    hopperReadings.add(Integer.valueOf(field.getText()));
                }
                long seed = crackHopperSeed(hopperReadings);
                resultLabel.setText("Cracked seed: 0x" + Long.toHexString(seed).toUpperCase());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter valid numbers for all hoppers.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.add(inputPanel, BorderLayout.CENTER);
        frame.add(crackButton, BorderLayout.SOUTH);
        frame.add(resultLabel, BorderLayout.NORTH);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    static long crackHopperSeed(List<Integer> hopperReadings) {
        if (hopperReadings.size() != 10) {
            throw new IllegalArgumentException("Must provide exactly 10 hopper readings");
        }

        DynamicProgram dp = DynamicProgram.create(LCG.JAVA);

        for (int reading : hopperReadings) {
            dp.add(JavaCalls.nextInt(64).equalTo(reading));
        }

        return dp.reverse().findFirst().orElseThrow(() -> new RuntimeException("No seed found"));
    }
}
