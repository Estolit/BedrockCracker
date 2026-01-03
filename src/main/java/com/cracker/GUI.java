package com.cracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class GUI {

    private JFrame frame;
    private JTabbedPane tabs;

    private JComboBox<String> versionBox;
    private JComboBox<String> widthBox;
    
    private final List<JTextField> hopperFields = new ArrayList<>();
    
    private JLabel resultLabel;

    private JTextField gameticksField;
    private JTextField endstoneField;
    private JTextField bedrockXField;
    private JTextField bedrockYField;
    private JTextField bedrockZField;
    
    private JCheckBox widthEnabledCheck;

    private JButton runButton;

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

        tabs.setEnabledAt(tabs.indexOfTab("Setup"), false);
        tabs.setEnabledAt(tabs.indexOfTab("Cracker"), false);

        resultLabel = new JLabel(" ");
        resultLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        content.add(tabs);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(content, BorderLayout.NORTH);
        mainPanel.add(resultLabel, BorderLayout.SOUTH);

        frame.setContentPane(mainPanel);
        frame.pack();
        frame.setResizable(false);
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
        content.setPreferredSize(new Dimension(400, 360));


        JLabel welcome = new JLabel("Welcome!");
        content.add(welcome);
        content.add(Box.createRigidArea(new Dimension(0, 8)));

        content.add(createLinkLabel(
                "In depth tutorial",
                "https://shattereddisk.github.io/rickroll/rickroll.mp4"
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
                "Kitty - Logger and development",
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

        versionBox = new JComboBox<>(new String[]{"1.5", "1.6", "1.7", "1.8"});
        versionBox.setSelectedIndex(-1);
        versionBox.setMaximumSize(new Dimension(50, 25));
        versionBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        panel.add(versionBox);

        versionBox.addActionListener(e -> {
            String selected = (String) versionBox.getSelectedItem();
            boolean enabled = selected != null && !selected.trim().isEmpty();

            tabs.setEnabledAt(tabs.indexOfTab("Setup"), enabled);
            tabs.setEnabledAt(tabs.indexOfTab("Cracker"), enabled);
        });

        tabs.addTab("Version", panel);
    }

    private void createSetupPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        panel.add(centeredLabel("Gameticks (Cracking → End Pillar)"));
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        gameticksField = createNumberField(5);
        panel.add(gameticksField);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        panel.add(centeredLabel("Endstone platform height"));
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        endstoneField = createNumberField(5);
        panel.add(endstoneField);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        panel.add(centeredLabel("Pillar width"));
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        JPanel widthRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        widthEnabledCheck = new JCheckBox();
        widthBox = new JComboBox<>(new String[]{"3", "5", "7", "9"});
        widthBox.setSelectedIndex(-1);
        widthBox.setMaximumSize(new Dimension(50, 25));
        widthBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        panel.add(widthBox);
        widthBox.setEnabled(false);
        widthEnabledCheck.addActionListener(e ->
        		widthBox.setEnabled(widthEnabledCheck.isSelected())
        );
        widthRow.add(widthEnabledCheck);
        widthRow.add(widthBox);
        panel.add(widthRow);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        panel.add(centeredLabel("Bedrock position"));
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        JPanel bedrockRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        bedrockXField = createNumberField(4);
        bedrockYField = createNumberField(4);
        bedrockZField = createNumberField(4);
        bedrockRow.add(new JLabel("X"));
        bedrockRow.add(bedrockXField);
        bedrockRow.add(new JLabel("Y"));
        bedrockRow.add(bedrockYField);
        bedrockRow.add(new JLabel("Z"));
        bedrockRow.add(bedrockZField);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(bedrockRow);
        
        JPanel buttonPanel = new JPanel();
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearClicked("setupTab"));
        buttonPanel.add(clearButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        tabs.addTab("Setup", panel);
    }

    private void createCrackerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel grid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        for (int i = 0; i < 16; i++) {
            gbc.gridx = i % 4;
            gbc.gridy = i / 4;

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
            grid.add(cell, gbc);
        }

        JPanel buttonPanel = new JPanel();
        runButton = new JButton("Run");
        runButton.setEnabled(false);
        JButton crackButton = new JButton("Crack");
        JButton clearButton = new JButton("Clear");
        runButton.addActionListener(e -> runClicked());
        crackButton.addActionListener(e -> crackClicked());
        clearButton.addActionListener(e -> clearClicked("crackerTab"));
        buttonPanel.add(runButton);
        buttonPanel.add(crackButton);
        buttonPanel.add(clearButton);

        panel.add(grid, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        tabs.addTab("Cracker", panel);
    }

private void crackClicked() {
    try {

        List<Integer> readings = new ArrayList<>();
        for (JTextField field : hopperFields) {
            readings.add(Integer.valueOf(field.getText().trim()));
        }
        readings = List.of(11, 3, 9, 7, 15, 0, 0, 13, 7, 5, 7, 0, 9, 6, 8, 8);
        Cracker.crackSeed(readings);

        resultLabel.setText("Cracked Seed: " + Cracker.cracked);

        runButton.setEnabled(true);

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
            frame,
            "Please enter valid numbers in all fields (Cracker)",
            "Invalid Input",
            JOptionPane.ERROR_MESSAGE
        );
    } catch (RuntimeException e) {
        resultLabel.setText("No seed found");
        runButton.setEnabled(false);
    }
}

    private void runClicked() {
        try {
            String xText = bedrockXField.getText().trim();
            int x;
            if (xText.equals("-0")) {
                x = -16;
            } else {
                x = Integer.parseInt(xText);
            }String zText = bedrockZField.getText().trim();
            
            int z;
            if (zText.equals("-0")) {
                z = -16;
            } else {
                z = Integer.parseInt(zText);
            }
            
            int y = Integer.parseInt(bedrockYField.getText().trim());
            int platformHeight = Integer.parseInt(endstoneField.getText().trim());
            int pillarHeight = y - platformHeight;
            if (pillarHeight < 7) {
                throw new IllegalArgumentException("End Pillar can't be that short.");
            }
            if (pillarHeight > 38) {
                throw new IllegalArgumentException("End Pillar can't be that tall.");
            }
            
            int pillarWidth = -1;
            boolean forceWidth = widthEnabledCheck.isSelected();
            if (forceWidth) {
            	pillarWidth = Integer.parseInt((String) widthBox.getSelectedItem());
            }
            
            int gameticks = Integer.parseInt(gameticksField.getText().trim());

            String version = (String) versionBox.getSelectedItem();
            System.out.println("Minecraft version: " + version);

            Cracker.pillarData pData = new Cracker.pillarData(x, z, pillarHeight, pillarWidth, forceWidth);

            Cracker.run(gameticks, pData);

            resultLabel.setText("Target Seed: " + Cracker.target + ". Advance " + Simulation.advanceTimes + " times."); // Change eventually

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                frame,
                "Please enter valid numbers in all fields (Setup)",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                frame,
                e.getMessage(),
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    private void clearClicked(String tab) {
        if ("crackerTab".equals(tab)) {
            for (JTextField field : hopperFields) {
                field.setText("");
            }
        runButton.setEnabled(false);
        } else if ("setupTab".equals(tab)) {
            gameticksField.setText("");
            endstoneField.setText("");
            widthBox.setSelectedIndex(-1);
            bedrockXField.setText("");
            bedrockYField.setText("");
            bedrockZField.setText("");
        }
        
        resultLabel.setText("Cleared");
    }
}
