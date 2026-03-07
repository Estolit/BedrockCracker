package com.cracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.event.PopupMenuListener;

import com.cracker.Heightmap.HeightMap;

import javax.swing.event.PopupMenuEvent;

public class GUI {


    //privates
    private final List<Map<String, Object>> designs = List.of(
            Map.of(
                    "name", "standard",
                    "versions", List.of("1.5", "1.6", "1.7", "1.8"),
                    "savestate", true
            ),
            Map.of(
                    "name", "kobra",
                    "versions", List.of("1.5", "1.6", "1.7"),
                    "savestate", false
            ),
            Map.of(
                    "name", "flying machine",
                    "versions", List.of("1.8"),
                    "savestate", false
            )
    );

    private JFrame frame;
    private JTabbedPane tabs;
    private static final float BASE_FONT_SIZE = 16f;

    private JComboBox<String> versionBox;
    private JCheckBox savestateCheck;

    private JTextField playerChunkXField;
    private JTextField playerChunkZField;

    private JTextField width;
    private JCheckBox multiplayerCheck;
    private JTextField renderDistanceField;
    private JTextField playerNumberField;
    private JPanel mobSwitchPanel;
    private JComboBox<String> designBox;
    private final List<JTextField> hopperFields = new ArrayList<>();
    
    private JLabel resultLabel;
    private JLabel schematicLabel;

    private JTextField gameticksField;
    private JTextField endstoneField;
    private JTextField bedrockXField;
    private JTextField bedrockYField;
    private JTextField bedrockZField;

    private JCheckBox devMode;
    private JCheckBox widthEnabledCheck;

    private JButton runButton;
    
    private File schematicFile;

    public void show() {
        frame = new JFrame("Bedrock Item RNG");
        URL iconUrl = App.class.getResource("/icon.png");
        frame.setIconImage(Toolkit.getDefaultToolkit().getImage(iconUrl));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        tabs = new JTabbedPane();

        createInfoPanel();
        createSettingsPanel();
        createSetupPanel();
        createCrackerPanel();

        tabs.setEnabledAt(tabs.indexOfTab("Setup"), false);
        tabs.setEnabledAt(tabs.indexOfTab("Cracker"), false);

        resultLabel = new JLabel(" ");
        resultLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(tabs, BorderLayout.CENTER);
        mainPanel.add(resultLabel, BorderLayout.SOUTH);

        frame.setContentPane(mainPanel);
        frame.setSize(600, 600);
        frame.setResizable(true);
        
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateFontSizes();
            }
        });
        
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    
    private void updateFontSizes() {
        int width = frame.getWidth();
        float scaleFactor = Math.max(0.85f, Math.min(1.8f, width / 600f));
        float newFontSize = BASE_FONT_SIZE * scaleFactor;
        
        updateComponentFonts(frame, newFontSize);
    }
    
    private void updateComponentFonts(java.awt.Component component, float fontSize) {
        if (component instanceof javax.swing.JComponent) {
            Font currentFont = component.getFont();
            if (currentFont != null) {
                component.setFont(currentFont.deriveFont(fontSize));
            }
        }
        
        if (component instanceof java.awt.Container) {
            for (java.awt.Component child : ((java.awt.Container) component).getComponents()) {
                updateComponentFonts(child, fontSize);
            }
        }
    }

    private JLabel createLinkLabel(String text, String url) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.CYAN);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    Desktop.getDesktop().browse(new URI(url));
                } catch (IOException | URISyntaxException ex) {
                    System.err.println("Failed to open link: " + ex.getMessage());
                }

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
        field.setHorizontalAlignment(JTextField.CENTER);

        Dimension pref = field.getPreferredSize();
        field.setMaximumSize(new Dimension(pref.width*4, pref.height*2));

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
        content.add(Box.createVerticalStrut(8));

        content.add(createLinkLabel(
                "In depth tutorial",
                "https://shattereddisk.github.io/rickroll/rickroll.mp4"
        ));

        content.add(Box.createVerticalStrut(4));

        content.add(createLinkLabel(
                "GitHub repository",
                "https://github.com/Estolit/BedrockCracker"
        ));

        content.add(Box.createHorizontalStrut(8));

        helpPanel.add(content, BorderLayout.NORTH);

        JPanel credits = new JPanel();
        credits.setLayout(new BoxLayout(credits, BoxLayout.Y_AXIS));
        credits.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JSeparator sep = new JSeparator();
        credits.add(sep);
        credits.add(Box.createVerticalStrut(6));

        JLabel creditTitle = new JLabel("Credits");
        creditTitle.setFont(creditTitle.getFont().deriveFont(creditTitle.getFont().getStyle() | java.awt.Font.BOLD));
        credits.add(creditTitle);

        credits.add(Box.createVerticalStrut(4));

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

        devMode = new JCheckBox("Developer Mode");

        helpPanel.add(devMode);

        tabs.addTab("Info", helpPanel);
    }


    private void createSettingsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JLabel versionLabel = new JLabel("Game Version");
        versionLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(versionLabel);
        panel.add(Box.createVerticalStrut(10));

        // version dropdown
        versionBox = new JComboBox<>(new String[]{"1.5", "1.6", "1.7", "1.8"});
        versionBox.setSelectedIndex(-1);
        versionBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        Dimension pref = versionBox.getPreferredSize();
        versionBox.setMaximumSize(new Dimension(pref.width*2, pref.height*2));
        panel.add(versionBox);

        // Add multiplayer checkbox
        multiplayerCheck = new JCheckBox("Multiplayer");
        multiplayerCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(multiplayerCheck);

        //render distance input
        JLabel renderDistanceLabel = new JLabel("Render Distance");
        renderDistanceLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(renderDistanceLabel);
        renderDistanceField = createNumberField(4);
        panel.add(Box.createVerticalStrut(5));
        panel.add(renderDistanceField);

        // player number input (only used for multiplayer)

        JLabel playerNumberLabel = new JLabel("Number of Players");
        playerNumberLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(playerNumberLabel);
        playerNumberField = createNumberField(4);
        panel.add(Box.createVerticalStrut(5));
        panel.add(playerNumberField);
        playerNumberField.setEnabled(false);
        playerNumberField.setVisible(false);
        playerNumberLabel.setVisible(false);

        // multi select for which mob switches were made
        mobSwitchPanel = new JPanel();
        mobSwitchPanel.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        mobSwitchPanel.setLayout(new BoxLayout(mobSwitchPanel, BoxLayout.Y_AXIS));
        mobSwitchPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel mobSwitchLabel = new JLabel("Mob Switches");
        mobSwitchLabel.setFont(mobSwitchLabel.getFont().deriveFont(mobSwitchLabel.getFont().getStyle() | java.awt.Font.BOLD));
        mobSwitchPanel.add(mobSwitchLabel);

        // add checkboxes for each mob
        String[] mobs = {"Hostile", "Passive", "Ambient", "Water"};
        for (String mob : mobs) {
            JCheckBox checkBox = new JCheckBox(mob);
            mobSwitchPanel.add(checkBox);
        }

        panel.add(mobSwitchPanel);
        
        panel.add(Box.createVerticalStrut(10));

        JLabel schematicTitle = new JLabel("Heightmap Schematic");
        schematicTitle.setFont(schematicTitle.getFont().deriveFont(Font.BOLD));
        schematicTitle.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(schematicTitle);

        JPanel schematicRow = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton chooseSchematic = new JButton("Choose File");
        JButton showSchematic = new JButton("Show");
        schematicLabel = new JLabel("No file selected");

        chooseSchematic.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Schematic Files (*.schematic)", "schematic"
            ));

            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                schematicFile = chooser.getSelectedFile();
                schematicLabel.setText(schematicFile.getName());
            }
        });

        showSchematic.addActionListener(e -> {
            if (schematicFile == null) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Please select a schematic file first.",
                        "No File Selected",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            try {
                SchematicLoader.SchematicData data = SchematicLoader.load(schematicFile);
                new SchematicViewer(data);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Failed to load schematic.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        });

        schematicRow.add(chooseSchematic);
        schematicRow.add(showSchematic);
        schematicRow.add(schematicLabel);

        panel.add(schematicRow);


        //savestate checkbox
        savestateCheck = new JCheckBox("Use Savestates");
        savestateCheck.setSelected(true);
        savestateCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(savestateCheck);

        // dropdown for design options including only things that are filtered by the version dropdown and savestate checkbox getDesign() function

        designBox = new JComboBox<>();
        designBox.setSelectedIndex(-1);
        designBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        Dimension pref2 = designBox.getPreferredSize();
        designBox.setMaximumSize(new Dimension(pref2.width*5, pref2.height*2));
        panel.add(Box.createVerticalStrut(10));


        versionBox.addActionListener(e -> {
            Object selected = versionBox.getSelectedItem();
            if (selected != null && !selected.toString().isEmpty()) {

                List<String> designs = getDesigns(Objects.requireNonNull(versionBox.getSelectedItem()).toString(), savestateCheck.isSelected());
                designBox.removeAllItems();
                for (String design : designs) {
                    designBox.addItem(design);
                }
                designBox.setSelectedIndex(0);
                panel.revalidate();
            }
        });

        savestateCheck.addActionListener(e -> {
            Object selected = versionBox.getSelectedItem();
            if (selected != null && !selected.toString().isEmpty()) {

                List<String> designs = getDesigns(Objects.requireNonNull(versionBox.getSelectedItem()).toString(), savestateCheck.isSelected());
                designBox.removeAllItems();
                for (String design : designs) {
                    designBox.addItem(design);
                }
                designBox.setSelectedIndex(0);
                panel.revalidate();
            }
        });

        panel.add(designBox);
        designBox.addPopupMenuListener(new PopupMenuListener() {
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                Object selected = versionBox.getSelectedItem();
                if (selected != null && !selected.toString().isEmpty()) {

                    List<String> designs = getDesigns(Objects.requireNonNull(versionBox.getSelectedItem()).toString(), savestateCheck.isSelected());
                    designBox.removeAllItems();
                    for (String design : designs) {
                        designBox.addItem(design);
                    }
                    designBox.setSelectedIndex(0);
                    panel.revalidate();
                }
            }


            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {

            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {

            }
        });


        // event listener for multiplayer checkbox to show/hide player number field and label
        multiplayerCheck.addActionListener(e -> {
            boolean enabled = multiplayerCheck.isSelected();
            // show or hide the player number field and label based on the multiplayer checkbox
            playerNumberField.setEnabled(enabled);
            playerNumberField.setVisible(enabled);

            playerNumberLabel.setVisible(enabled);
            // update the layout to account for the visibility change
            panel.revalidate();
        });

        versionBox.addActionListener(e -> {
            String selected = (String) versionBox.getSelectedItem();
            boolean enabled = selected != null && !selected.trim().isEmpty();

            tabs.setEnabledAt(tabs.indexOfTab("Setup"), enabled);
            tabs.setEnabledAt(tabs.indexOfTab("Cracker"), enabled);
        });

        tabs.addTab("Settings", panel);
    }

    private void createSetupPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        panel.add(centeredLabel("Gameticks (Cracking → End Pillar)"));
        panel.add(Box.createVerticalStrut(5));
        gameticksField = createNumberField(5);
        panel.add(gameticksField);
        panel.add(Box.createVerticalStrut(5));

        panel.add(centeredLabel("Endstone platform height"));
        panel.add(Box.createVerticalStrut(5));
        endstoneField = createNumberField(5);
        panel.add(endstoneField);
        panel.add(Box.createVerticalStrut(5));

        panel.add(centeredLabel("Pillar width"));
        panel.add(Box.createVerticalStrut(5));
        JPanel widthRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        widthEnabledCheck = new JCheckBox();
        width = createNumberField(4);
        width.setAlignmentX(JTextField.CENTER_ALIGNMENT);
        width.setEnabled(false);
        widthEnabledCheck.addActionListener(e ->
        		width.setEnabled(widthEnabledCheck.isSelected())
        );
        widthRow.add(widthEnabledCheck);
        widthRow.add(width);
        panel.add(widthRow);
        panel.add(Box.createVerticalStrut(12));

        panel.add(centeredLabel("Bedrock position"));
        panel.add(Box.createVerticalStrut(5));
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
        panel.add(Box.createVerticalStrut(5));
        panel.add(bedrockRow);

        playerChunkXField = createNumberField(4);
        playerChunkZField = createNumberField(4);

        JPanel playerChunkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        playerChunkRow.add(new JLabel("Player Chunk X"));
        playerChunkRow.add(playerChunkXField);
        playerChunkRow.add(new JLabel("Player Chunk Z"));
        playerChunkRow.add(playerChunkZField);
        panel.add(Box.createVerticalStrut(5));
        panel.add(playerChunkRow);

        JPanel buttonPanel = new JPanel();
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearClicked("setupTab"));
        buttonPanel.add(clearButton);

        JButton testButton = new JButton("Test");

        buttonPanel.add(testButton);
        testButton.setEnabled(false);
        testButton.setVisible(false);
        //if dev mode is on in the info tab
        devMode.addActionListener(e -> {
            testButton.setEnabled(devMode.isSelected());
            testButton.setVisible(devMode.isSelected());
        });

        testButton.addActionListener(e -> {
            bedrockXField.setText("21");
            bedrockYField.setText("13");
            bedrockZField.setText("6");
            gameticksField.setText("1");
            endstoneField.setText("0");
        });

        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        tabs.addTab("Setup", panel);
    }

    private void createCrackerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel grid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;

        for (int i = 0; i < 16; i++) {
            gbc.gridx = i % 4;
            gbc.gridy = i / 4;

            JPanel cell = new JPanel();
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            JLabel label = new JLabel("Hopper " + (i + 1));
            label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            JTextField field = createNumberField(4);
            field.setAlignmentX(JTextField.CENTER_ALIGNMENT);
            hopperFields.add(field);

            cell.add(label);
            cell.add(Box.createVerticalStrut(5));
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
        JButton testButton = new JButton("Test");

        buttonPanel.add(testButton);
        testButton.setEnabled(false);
        testButton.setVisible(false);
        //if dev mode is on in the info tab
        devMode.addActionListener(e -> {
            testButton.setEnabled(devMode.isSelected());
            testButton.setVisible(devMode.isSelected());
        });

        testButton.addActionListener(e -> {
            List<Integer> readings = List.of(11, 3, 9, 7, 15, 0, 0, 13, 7, 5, 7, 0, 9, 6, 8, 8);
            for (JTextField field : hopperFields) {
                field.setText(readings.get(hopperFields.indexOf(field)).toString());
            }
            panel.revalidate();
        });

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
	//        readings = List.of(11, 3, 9, 7, 15, 0, 0, 13, 7, 5, 7, 0, 9, 6, 8, 8);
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
        System.out.println("run clicked");
        if (!renderDistanceField.getText().isEmpty()) Settings.renderDistance = Integer.parseInt(renderDistanceField.getText().trim());

        Settings.multiplayer = multiplayerCheck.isSelected();
        if (Settings.multiplayer) {
            if (!playerNumberField.getText().isEmpty()) Settings.numPlayers = Integer.parseInt(playerNumberField.getText().trim());
        } else {
            Settings.numPlayers = 1;
        }
        Settings.gameVersion = Objects.requireNonNull(versionBox.getSelectedItem()).toString();
        Settings.design = Objects.requireNonNull(designBox.getSelectedItem()).toString();
        Settings.mobSwitches = new ArrayList<>();
        for (java.awt.Component comp : mobSwitchPanel.getComponents()) {
            if (comp instanceof JCheckBox checkBox) {
                if (checkBox.isSelected()) {
                    Settings.mobSwitches.add(checkBox.getText());
                }
            }
        }

        if (!playerChunkXField.getText().isEmpty() && !playerChunkZField.getText().isEmpty()) {
            Settings.playerChunk[0] = Integer.parseInt(playerChunkXField.getText().trim());
            Settings.playerChunk[1] = Integer.parseInt(playerChunkZField.getText().trim());
        }


        try {
        	
        	// Schematic reading and heightmap initialization.
                
            Settings.schematic = SchematicLoader.load(schematicFile);
                
            Settings.heightMap = new HeightMap();
            
            // Coordinate correction for negative zero values.
        	
            String xText = bedrockXField.getText().trim();
            int x;
            if (xText.equals("-0")) {
                x = -16;
            } else {
                x = Integer.parseInt(xText);
            }
            String zText = bedrockZField.getText().trim();
            
            int z;
            if (zText.equals("-0")) {
                z = -16;
            } else {
                z = Integer.parseInt(zText);
            }
            
            // Pillar height calculation and boundaries.
            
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
            	pillarWidth = Integer.parseInt(width.getText());
            }
            
            // 
            
            int gameticks = Integer.parseInt(gameticksField.getText().trim());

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
		} catch (IOException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Unless all mobswitches are selected, a schematic file must be selected in order to simulate mob spawning algorithm.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
                );
		}
    }
    private void clearClicked(String tab) {
        // add confirmation dialog
        int response = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to clear all fields in this tab?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION
        );
        if (response != JOptionPane.YES_OPTION) {
            return;
        }
        if ("crackerTab".equals(tab)) {
            for (JTextField field : hopperFields) {
                field.setText("");
            }
        runButton.setEnabled(false);
        } else if ("setupTab".equals(tab)) {
            gameticksField.setText("");
            endstoneField.setText("");
            width.setText("");
            bedrockXField.setText("");
            bedrockYField.setText("");
            bedrockZField.setText("");
        }
        
        resultLabel.setText("Cleared");
    }

    public List<String> getDesigns(String version, boolean savestate) {
        List<String> matches = new ArrayList<>();

        for (Map<String, Object> design : designs) {
            //noinspection unchecked
            List<String> versions = (List<String>) design.get("versions");
            boolean designSavestate = (Boolean) design.get("savestate");
            if (versions.contains(version) && designSavestate == savestate) {
                matches.add((String) design.get("name"));
            }
        }

        return matches;
    }

}

