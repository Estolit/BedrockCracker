package com.cracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import com.cracker.SpikeCracker.SpikeData;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;

public class GUI {

    private JFrame frame;
    private JTabbedPane tabs;

    private JComboBox<String> versionBox;
    private final List<JTextField> hopperFields = new ArrayList<>();
    private JLabel resultLabel;

    private JTextField gameticksField;
    private JTextField pillarHeightField;
    private JTextField pillarRadiusField;
    private JTextField bedrockXField;
    private JTextField bedrockYField;
    private JTextField bedrockZField;

    public void show() {
        frame = new JFrame("Bedrock Item RNG");
        URL iconUrl = App.class.getResource("/icon.png");
        frame.setIconImage(Toolkit.getDefaultToolkit().getImage(iconUrl));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        
        tabs = new JTabbedPane();

        createInfoPanel();
        createVersionPanel();
        createSetupPanel();
        createCrackerPanel();

        resultLabel = new JLabel(" ");
        resultLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        content.add(tabs);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(content, BorderLayout.NORTH);
        mainPanel.add(resultLabel, BorderLayout.SOUTH);

        frame.setContentPane(mainPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JLabel createLinkLabel(String text, String url) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.BLUE.darker());
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    Desktop.getDesktop().browse(new URI(url));
                } catch (IOException | URISyntaxException ex) {}
            }
        });

        return label;
    }

    private JLabel centeredLabel(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        return label;
    }

    private static JTextField createNumberField(int columns) {
        JTextField field = new JTextField(columns);
        field.setMaximumSize(new Dimension(60, 25));
        field.setHorizontalAlignment(JTextField.CENTER);

        field.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '-' && c != '\b') {
                    e.consume();
                }
            }
        });

        return field;
    }

    private void createInfoPanel() {
        JPanel helpPanel = new JPanel(new BorderLayout());
        helpPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome!");
        content.add(welcome);
        content.add(Box.createRigidArea(new Dimension(0, 8)));

        content.add(createLinkLabel(
                "In depth tutorial",
                "https://youtu.be/dQw4w9WgXcQ"
        ));

        content.add(Box.createRigidArea(new Dimension(0, 4)));

        content.add(createLinkLabel(
                "GitHub repository",
                "https://github.com/Estolit/BedrockCracker"
        ));

        helpPanel.add(content, BorderLayout.NORTH);

        JPanel credits = new JPanel();
        credits.setLayout(new BoxLayout(credits, BoxLayout.Y_AXIS));
        credits.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JSeparator sep = new JSeparator();
        credits.add(sep);
        credits.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel creditTitle = new JLabel("Credits");
        creditTitle.setFont(creditTitle.getFont().deriveFont(creditTitle.getFont().getStyle() | java.awt.Font.BOLD));
        credits.add(creditTitle);

        credits.add(Box.createRigidArea(new Dimension(0, 4)));

        credits.add(createLinkLabel(
                "Estolit - Documentation and development",
                "https://github.com/Estolit/"
        ));
                credits.add(createLinkLabel(
                "Kittycat7J - Logger and development",
                "https://github.com/Kittycat7J"
        ));
                credits.add(createLinkLabel(
                "Matthew Bolan - LattiCG",
                "https://github.com/mjtb49"
        ));

        helpPanel.add(credits, BorderLayout.SOUTH);

        tabs.addTab("Info", helpPanel);
    }


    private void createVersionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JLabel label = new JLabel("Game Version");
        label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        versionBox = new JComboBox<>(new String[]{"1.5", "1.6","1.7","1.8"});
        versionBox.setMaximumSize(new Dimension(50, 25));
        versionBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        panel.add(versionBox);

        tabs.addTab("Version", panel);
    }

    private void createSetupPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        panel.add(centeredLabel("Gameticks (Cracking → End Pillar)"));
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        gameticksField = createNumberField(10);
        panel.add(gameticksField);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        panel.add(centeredLabel("Pillar size"));
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        JPanel pillarRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 1));
        pillarHeightField = createNumberField(4);
        pillarRadiusField = createNumberField(4);

        pillarRow.add(new JLabel("Height"));
        pillarRow.add(pillarHeightField);
        pillarRow.add(new JLabel("Radius"));
        pillarRow.add(pillarRadiusField);

        panel.add(pillarRow);

        panel.add(centeredLabel("Bedrock position"));

        JPanel bedrockRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 1, 0));
        bedrockXField = createNumberField(4);
        bedrockYField = createNumberField(4);
        bedrockZField = createNumberField(4);

        bedrockRow.add(new JLabel("X"));
        bedrockRow.add(bedrockXField);
        bedrockRow.add(new JLabel("Y"));
        bedrockRow.add(bedrockYField);
        bedrockRow.add(new JLabel("Z"));
        bedrockRow.add(bedrockZField);

        panel.add(Box.createRigidArea(new Dimension(0, 2)));
        panel.add(bedrockRow);

        tabs.addTab("Setup", panel);

        JPanel buttonPanel = new JPanel();
        JButton crackButton = new JButton("Crack");
        JButton clearButton = new JButton("Clear");
        crackButton.addActionListener(e -> crackSpike());
        clearButton.addActionListener(e -> clear("Setup"));
        buttonPanel.add(crackButton);
        buttonPanel.add(clearButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void createCrackerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel grid = new JPanel(new GridLayout(4, 4, 10, 10));
        hopperFields.clear();

        for (int i = 0; i < 16; i++) {
            JPanel cell = new JPanel();
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            JLabel label = new JLabel("Hopper " + (i + 1));
            label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            JTextField field = new JTextField(4);
            field.setMaximumSize(new Dimension(50, 25));
            field.setAlignmentX(JTextField.CENTER_ALIGNMENT);
            hopperFields.add(field);

            cell.add(label);
            cell.add(Box.createRigidArea(new Dimension(0, 5)));
            cell.add(field);
            grid.add(cell);
        }

        JPanel buttonPanel = new JPanel();
        JButton crackButton = new JButton("Crack");
        JButton clearButton = new JButton("Clear");
        crackButton.addActionListener(e -> crackHopper());
        clearButton.addActionListener(e -> clear("Cracker"));
        buttonPanel.add(crackButton);
        buttonPanel.add(clearButton);

        panel.add(grid, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        tabs.addTab("Cracker", panel);
    }

    private static long crackSeed(List<Integer> hopperReadings) {
        if (hopperReadings.size() != 16) {
            throw new IllegalArgumentException("Must provide exactly 16 hopper readings");
        }

        DynamicProgram dp = DynamicProgram.create(LCG.JAVA);

        for (int reading : hopperReadings) {
            dp.add(JavaCalls.nextInt(16).equalTo(reading));
        }

        return dp.reverse().findFirst().orElseThrow(() -> new RuntimeException("No seed found"));
    }

    private void crackSpike() {
        try {
            int x = Integer.parseInt(bedrockXField.getText());
            int y = Integer.parseInt(bedrockYField.getText());
            int z = Integer.parseInt(bedrockZField.getText());

            int height = y - Integer.parseInt(pillarHeightField.getText());
            int radius = Integer.parseInt(pillarRadiusField.getText());

            SpikeCracker.SpikeData pillar = new SpikeData(x, z, y, height, radius);
            java.util.stream.LongStream validSeeds = SpikeCracker.crackEndSpikeSeed(pillar);
            System.out.println(pillar);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Please enter valid numbers in all fields",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void crackHopper() {
//        try {
//            int x = Integer.parseInt(bedrockXField.getText());
//            int y = Integer.parseInt(bedrockYField.getText());
//            int z = Integer.parseInt(bedrockZField.getText());
//
//            int height = y - Integer.parseInt(pillarHeightField.getText());
//            int radius = Integer.parseInt(pillarRadiusField.getText());
//
//            SpikeCracker.SpikeData pillar = new SpikeData(x, z, y, height, radius);
//            java.util.stream.LongStream validSeeds = SpikeCracker.crackEndSpikeSeed(pillar);
//            System.out.println(pillar);
//
//        } catch (NumberFormatException ex) {
//            JOptionPane.showMessageDialog(
//                frame,
//                "Please enter valid numbers in all fields",
//                "Invalid Input",
//                JOptionPane.ERROR_MESSAGE
//            );
//        }

        try {
            List<Integer> readings = new ArrayList<>();
            for (JTextField field : hopperFields) {
                readings.add(Integer.valueOf(field.getText().trim()));
            }

            int gameticks = Integer.parseInt(gameticksField.getText().trim());
            String version = (String) versionBox.getSelectedItem();

            System.out.println("Selected version: " + version);

            try {
                long seed = crackSeed(readings);
                Random random = new Random();
                long expected = Simulation.Simulate(random, seed, gameticks);

                resultLabel.setText("Cracked seed: " + seed);
                System.out.println("Expected seed: " + expected);
            } catch (RuntimeException e) {
                if (e.getMessage().equals("No seed found")) {
                    resultLabel.setText("No seed found");
                } else {
                    throw e;
                }
            }


        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    frame,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clear(String tab) {
        if (tab == null) return;

        switch (tab) {
            case "Cracker":
                for (JTextField field : hopperFields) {
                    field.setText("");
                }
                resultLabel.setText("Cleared Cracker tab");
                break;

            case "Setup":
                gameticksField.setText("");
                if (pillarHeightField != null) pillarHeightField.setText("");
                if (pillarRadiusField != null) pillarRadiusField.setText("");
                if (bedrockXField != null) bedrockXField.setText("");
                if (bedrockYField != null) bedrockYField.setText("");
                if (bedrockZField != null) bedrockZField.setText("");
                resultLabel.setText("Cleared Setup tab");
                break;
        }
    }
}
