package com.cracker.gui;

import com.cracker.design.Design;
import com.cracker.design.Schematic;
import com.cracker.design.SchematicViewer;
import com.cracker.design.Design.DesignEntry;
import com.cracker.design.Schematic.SchematicData;
import com.cracker.manipulation.Reversal;
import com.cracker.manipulation.Simulation;
import com.cracker.settings.Settings.UserSettings;
import com.cracker.settings.Settings.Vec3i;
import com.cracker.App;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;

import java.io.File;
import java.io.IOException;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

import java.util.*;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class GUI {
	
	/*
	 * Private declarations, ordered by purpose.
	 */

	private JFrame frame;
	private JTabbedPane tabs;

	private static final float BASE_FONT_SIZE = 14f;

	// Info panel

	private JCheckBox devMode;

	// Settings panel

	private JComboBox<String> versionBox;
	private JComboBox<String> designBox;

	private JTextField controlPlayerXField;
	private JTextField controlPlayerYField;
	private JTextField controlPlayerZField;

	private JTextField extraPlayerXField;
	private JTextField extraPlayerYField;
	private JTextField extraPlayerZField;
	
	private JCheckBox[] mobSwitches;
	
	private JTextField playerNumberField;

	private JLabel extraPlayerLabel;

	private JButton schematicChooseButton;
	private JButton schematicShowButton;
	private JLabel schematicSelectedLabel;

	private JSlider renderDistanceSlider;

	private FileDialog schematicDialog;

	private JCheckBox widthEnabledCheck;
	private JCheckBox multiplayerCheck;

	// Setup panel

	private JTextField gameticksField;

	private JTextField endstoneField;
	private JComboBox<Integer> width;

	private JTextField bedrockXField;
	private JTextField bedrockYField;
	private JTextField bedrockZField;

	// Cracker panel

	private final List<JTextField> hopperFields = new ArrayList<>();

	private JLabel resultLabel;
    
    /*
     * Frame creation and initialization.
     * 
     * This method starts the program by creating a frame. The frame is set a name and a bedrock block icon.
     * A tabbed panel is created and later added to the frame. Four panels are added: Info, Settings, Setup, and Cracker.
     * At the bottom, the frame contains a label that will display information about the state and outputs of different processes in the program. It's blank on start.
     * 
     */

    public void show() {
    	
    	final String FRAME_NAME = "Bedrock Item RNG"; // TODO (Maybe change the name)
    	
    	final int MIN_FRAME_WIDTH = 350;
    	final int MIN_FRAME_HEIGHT = 310;
    	
    	final int DEFAULT_FRAME_WIDTH = 620;
    	final int DEFAULT_FRAME_HEIGHT = 580;
    	
    	final int PADDING = 8;
    	
        frame = new JFrame(FRAME_NAME); 
        
        URL iconUrl = App.class.getResource("/images/icon.png");
        frame.setIconImage(Toolkit.getDefaultToolkit().getImage(iconUrl));
        
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        tabs = new JTabbedPane();

        createInfoPanel();
        createSettingsPanel();
        createCrackerPanel();

        resultLabel = new JLabel(" ");
        resultLabel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(tabs, BorderLayout.CENTER);
        mainPanel.add(resultLabel, BorderLayout.SOUTH);

        frame.setContentPane(mainPanel);
        frame.setSize(DEFAULT_FRAME_WIDTH, DEFAULT_FRAME_HEIGHT);
        frame.setMinimumSize(new Dimension(MIN_FRAME_WIDTH, MIN_FRAME_HEIGHT));
        frame.setResizable(true);
        
        frame.addComponentListener(new ComponentAdapter() { // Notify the program the window size has changed.
            @Override
            public void componentResized(ComponentEvent e) { 
                updateFontSizes();
            }
        });
        
        toggleDarkMode(true);
        
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    
    /* 
     * Information tab.
     * 
     * It contains a welcome message, a YouTube link to the tutorial on the usage, a GitHub link to the public repository, a credit section with more links, a Dark Mode checkbox and a Developer Mode checkbox.
     * The Dark Mode will switch between light mode and dark mode from FlatLaf. It defaults to dark mode on start.
     * The Developer Mode will display a test button in both Settings and Cracker tabs that will automatically fill the inputs with randomly generated working values.
     */

    private void createInfoPanel() {
    	
    	final int PADDING = 10;
    	
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        
        infoPanel.add(createInfoNorth(), BorderLayout.NORTH);
        infoPanel.add(createInfoSouth(), BorderLayout.SOUTH);
        
        tabs.addTab("Info", getScrollPane(infoPanel));
        
    }
    
    private JPanel createInfoNorth() {
    	
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

        northPanel.add(new JLabel("Welcome!"));
        
        northPanel.add(Box.createVerticalStrut(8));

        northPanel.add(createLinkLabel(
                "In depth tutorial",
                "https://shattereddisk.github.io/rickroll/rickroll.mp4"
        ));

        northPanel.add(Box.createVerticalStrut(4));

        northPanel.add(createLinkLabel(
                "GitHub repository",
                "https://github.com/Estolit/BedrockCracker"
        ));
        
        return northPanel;
        
    }
    
    private JPanel createInfoSouth() {

        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        
        JCheckBox darkMode = new JCheckBox("Dark Mode");
        darkMode.setSelected(true);
        southPanel.add(darkMode);
        darkMode.addActionListener(e -> { toggleDarkMode(darkMode.isSelected()); });
        
        devMode = new JCheckBox("Developer Mode");
        southPanel.add(devMode);
        southPanel.add(Box.createVerticalStrut(6));
        
        addCredits(southPanel);
        
        return southPanel;
    }

    public void toggleDarkMode(boolean dark) {
        try {
            if (dark) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
            }
            SwingUtilities.updateComponentTreeUI(frame);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void addCredits(JPanel panel) {
    	
        panel.add(new JSeparator());
        
        panel.add(Box.createVerticalStrut(6));

        JLabel creditTitle = new JLabel("Credits");
        creditTitle.setFont(creditTitle.getFont().deriveFont(Font.BOLD));
        panel.add(creditTitle);

        panel.add(Box.createVerticalStrut(6));
        
        String[][] creditList = {
			    new String[]{"Estolit - Documentation and development", "https://github.com/Estolit/"},
			    new String[]{"Kittycat7J - Logger and development", "https://github.com/Kittycat7J"},
			    new String[]{"Matthew Bolan - LattiCG", "https://github.com/mjtb49"}
        };

        for (String[] pair : creditList) {
        	panel.add(createLinkLabel(pair[0], pair[1]));
        	panel.add(Box.createVerticalStrut(4));
        }

    }
    
    
    /*
     * Settings tab.
     * 
     * It displays a Minecraft version selection, a multiplayer checkbox, a dynamic slider for the render distance entry, checkboxes for mob switches in the setup, and the design selection.
     * The multiplayer checkbox, if selected, will display a new cell for the user to indicate the number of players that will be in the End dimension during the attempt.
     * The dynamic slider will dynamically change the maximum render distance value, depending on the game version.
     * If the passive mob switch is left unmarked, a cell in the Setup tab will appear, the user must input the total world time as gameticks, in order to synchronize the program with Minecraft's passive mob spawning.
     * The design selection is dynamic too. It will allow the user choose between different available setups for each game version. It will also allow for a "custom" setup selection.
     * If the custom setup is selected, the panel will be moved to the left half of the tab. In the right one, settings such us player coordinates will appear.
     * A file selection for the schematic of the setup will also appear below the design selection.
     */

    private void createSettingsPanel() {
    	
    	final int GRID_ROWS = 2;
    	final int GRID_COLUMNS = 2;
    	
    	final int GAP_X = 10;
    	final int GAP_Y = 10;
    	
    	final int MAX_CELL_WIDTH = 600;
    	final int MAX_CELL_HEIGHT = 500;
    	
    	final int PADDING = 10;
    	
        JPanel settingsPanel = new JPanel(new BorderLayout());
        settingsPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        
    	JPanel settingsGrid = new JPanel(new GridLayout(GRID_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
    	
    	settingsGrid.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    	
    	settingsGrid.add(wrapPanel(minecraftSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(wrapPanel(setupSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(wrapPanel(designSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(wrapPanel(mobSpawningSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	
        settingsPanel.add(getScrollPane(wrapPanel(settingsGrid, GRID_COLUMNS * MAX_CELL_WIDTH, GRID_ROWS * MAX_CELL_HEIGHT)));
        settingsPanel.add(createButtonPanel(), BorderLayout.SOUTH);
        
        tabs.addTab("Settings", settingsPanel);
    }
    
    private JPanel minecraftSettings() {
    	
    	final int GRID_ROWS = 0;
    	final int GRID_COLUMNS = 1;
    	
    	final int GAP_X = 10;
    	final int GAP_Y = 10;
    	
    	final int PADDING = 10;
    	
        JPanel northWestPanel = new JPanel(new GridLayout(GRID_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        
        TitledBorder titledBorder = new TitledBorder("Minecraft");
        titledBorder.setTitleFont(titledBorder.getTitleFont().deriveFont(Font.BOLD));
        northWestPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));

        addVersionEntry(northWestPanel);
        
        addMultiplayerEntry(northWestPanel);
        
        addRenderDistanceSlider(northWestPanel);
        
    	return northWestPanel;
    }
    
    private void addVersionEntry(JPanel panel) {
    	
    	JPanel versionPanel = new JPanel();
    	versionPanel.setLayout(new BoxLayout(versionPanel, BoxLayout.Y_AXIS));
    	
        JLabel versionLabel = new JLabel("Game Version");
        versionLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        
        versionPanel.add(versionLabel);
        versionPanel.add(Box.createVerticalStrut(5));
        
        versionBox = new JComboBox<>(new String[]{"1.5", "1.6", "1.7", "1.8"}); // TODO
        versionBox.setSelectedIndex(0);
        versionBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        Dimension pref = versionBox.getPreferredSize();
        versionBox.setMaximumSize(new Dimension(pref.width*2, pref.height*2));
        
        versionPanel.add(versionBox);
        
        panel.add(versionPanel);
        
        versionBox.addActionListener(e -> { // If the version changes, render distance slider maximum value and designs may vary.
        	
            Object selected = versionBox.getSelectedItem();
            


            if (selected.equals("1.8")) {
                renderDistanceSlider.setMaximum(32);
            } else {
                renderDistanceSlider.setMaximum(16);

                if (renderDistanceSlider.getValue() > 16) {
                    renderDistanceSlider.setValue(16);
                }
            }

            designBox.removeAllItems();
            for (String design : getDesigns(selected.toString())) {
                designBox.addItem(design);
            }
            designBox.setSelectedIndex(0);
            
            
            // Code down here was meant to disable other tabs until the version had been selected. Maybe we should reconsider adding this when we work out a different method of reversing the seed pre1.5
            
//          String selected = (String) versionBox.getSelectedItem();
//          boolean enabled = selected != null && !selected.trim().isEmpty();
//
//          tabs.setEnabledAt(tabs.indexOfTab("Setup"), enabled);
//          tabs.setEnabledAt(tabs.indexOfTab("Cracker"), enabled);
        });
    }
    
    private void addMultiplayerEntry(JPanel panel) {
    	
    	JPanel multiplayerPanel = new JPanel();
    	multiplayerPanel.setLayout(new BoxLayout(multiplayerPanel, BoxLayout.Y_AXIS));
    	
    	multiplayerPanel.add(Box.createVerticalStrut(10));
    	
    	JLabel multiplayerLabel = centeredLabel("Multiplayer");
    	multiplayerPanel.add(multiplayerLabel);
    	
    	multiplayerPanel.add(Box.createVerticalStrut(5));
    	
    	JPanel multiplayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
    	
        multiplayerCheck = new JCheckBox();
        multiplayerCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
        multiplayerRow.add(multiplayerCheck);
        
        playerNumberField = createNumberField(5);
        playerNumberField.putClientProperty("JTextField.placeholderText", "Players");
        multiplayerRow.add(playerNumberField);
        playerNumberField.setEnabled(false);
        
        multiplayerPanel.add(multiplayerRow);
        
        panel.add(multiplayerPanel);
        
        multiplayerCheck.addActionListener(e -> { // Show or hide player number field and label.
        	
        	playerNumberField.setEnabled(multiplayerCheck.isSelected());
            
            updatePosFields();
            
        });

        playerNumberField.getDocument().addDocumentListener(new DocumentListener() { // Will change "player" to "players" if the number of extra players is 2 or more.
            @Override
           public void insertUpdate(DocumentEvent e) {
               update();
            }
           @Override
           public void removeUpdate(DocumentEvent e) {
               update();
           }

           @Override
           public void changedUpdate(DocumentEvent e) {

           }
           private void update() {
        	   
        	   String dynamicPlurality = Integer.parseInt(playerNumberField.getText().trim()) > 2 ? "Extra players coordinates" : "Extra player coordinates";

               extraPlayerLabel.setText(dynamicPlurality);
           }

       });
    }
    
    private void addRenderDistanceSlider(JPanel panel) {
    	
    	JPanel renderDistancePanel = new JPanel();
    	renderDistancePanel.setLayout(new BoxLayout(renderDistancePanel, BoxLayout.Y_AXIS));
    	
        JLabel renderDistanceLabel = new JLabel("Render distance: " + "16");
        renderDistanceLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        renderDistancePanel.add(renderDistanceLabel);
        
        renderDistanceSlider = new JSlider(1, 16, 16);
        renderDistanceSlider.setMinorTickSpacing(1);
        renderDistanceSlider.setPaintTicks(true);
        renderDistanceSlider.setPaintLabels(true);
        renderDistanceSlider.setAlignmentX(JSlider.CENTER_ALIGNMENT);
        renderDistanceSlider.setMaximumSize(new Dimension(200, 60));
        
        renderDistanceSlider.addChangeListener(e -> {
        	
            renderDistanceLabel.setText("Render distance: " + String.valueOf(renderDistanceSlider.getValue())); // Update the displayed value over the slider.
        });

        renderDistancePanel.add(renderDistanceSlider);
        
        panel.add(renderDistancePanel);
    }

    /*
     * Mob Spawning settings
     */
    
    private JPanel mobSpawningSettings() {
    	
    	final int DYNAMIC_ROWS = 0;
    	final int GRID_COLUMNS = 1;
    	
    	final int GAP_X = 10;
    	final int GAP_Y = 10;
    	
    	final int PADDING = 10;

        JPanel rightPanel = new JPanel(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        
        TitledBorder titledBorder = new TitledBorder("Mob Spawning");
        titledBorder.setTitleFont(titledBorder.getTitleFont().deriveFont(Font.BOLD));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
    	
        addMobSwitchPanel(rightPanel);
        
        JPanel playerCoords = new JPanel();
        playerCoords.setLayout(new BoxLayout(playerCoords, BoxLayout.Y_AXIS));

        addControlPlayer(playerCoords);
        
        addExtraPlayer(playerCoords);
        
        rightPanel.add(playerCoords);

    	return rightPanel;
    }
    
    private void addMobSwitchPanel(JPanel panel) {
    	
        JPanel mobSwitchPanel = new JPanel();
        mobSwitchPanel.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        mobSwitchPanel.setLayout(new BoxLayout(mobSwitchPanel, BoxLayout.Y_AXIS));

        JLabel mobSwitchLabel = new JLabel("Mob Switches");
        mobSwitchPanel.add(mobSwitchLabel);
        
        mobSwitchPanel.add(Box.createVerticalStrut(5));   
        
        mobSwitches = new JCheckBox[] {
        		new JCheckBox("Hostile"), 
        		new JCheckBox("Passive"), 
        		new JCheckBox("Water"), 
        		new JCheckBox("Ambient")};

        for (JCheckBox mobSwitch : mobSwitches) {
        	
            mobSwitch.setSelected(true);
            
            mobSwitch.addActionListener(e -> {
                updatePosFields();
                /* TODO ?
                if (Objects.equals(checkBox.getText(), "Passive")) {
                    System.out.println("Passive mob switch toggled: " + checkBox.isSelected());
                }
                */
            });

            mobSwitchPanel.add(mobSwitch);
        }
        
        mobSwitchPanel.add(Box.createVerticalStrut(5));
        
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.add(mobSwitchPanel);

        panel.add(wrapper);

    }
    
    private void addControlPlayer(JPanel panel) {
    	
    	JPanel controlPlayerPanel = new JPanel();
    	controlPlayerPanel.setLayout(new BoxLayout(controlPlayerPanel, BoxLayout.Y_AXIS));
    	
        JLabel controlPlayerLabel = centeredLabel("Player coordinates"); // TODO
        controlPlayerPanel.add(controlPlayerLabel);
    	
        JPanel controlPlayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        controlPlayerXField = createNumberField(4);
        controlPlayerYField = createNumberField(4);
        controlPlayerZField = createNumberField(4);
        controlPlayerXField.setEnabled(false);
        controlPlayerYField.setEnabled(false);
        controlPlayerZField.setEnabled(false);
        controlPlayerXField.putClientProperty("JTextField.placeholderText", "X");
        controlPlayerYField.putClientProperty("JTextField.placeholderText", "Y");
        controlPlayerZField.putClientProperty("JTextField.placeholderText", "Z");

        controlPlayerRow.add(controlPlayerXField);
        controlPlayerRow.add(controlPlayerYField);
        controlPlayerRow.add(controlPlayerZField);

        controlPlayerPanel.add(controlPlayerRow);
        
        panel.add(controlPlayerPanel);
    }
    
    private void addExtraPlayer(JPanel panel) {
    	
    	JPanel extraPlayerPanel = new JPanel();
    	extraPlayerPanel.setLayout(new BoxLayout(extraPlayerPanel, BoxLayout.Y_AXIS));
    	
    	extraPlayerLabel = centeredLabel("Extra player coordinates");
        extraPlayerPanel.add(extraPlayerLabel);
        
        JPanel extraPlayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        extraPlayerXField = createNumberField(4);
        extraPlayerYField = createNumberField(4);
        extraPlayerZField = createNumberField(4);
        extraPlayerXField.setEnabled(false);
        extraPlayerYField.setEnabled(false);
        extraPlayerZField.setEnabled(false);
        extraPlayerXField.putClientProperty("JTextField.placeholderText", "X");
        extraPlayerYField.putClientProperty("JTextField.placeholderText", "Y");
        extraPlayerZField.putClientProperty("JTextField.placeholderText", "Z");

        extraPlayerRow.add(extraPlayerXField);
        extraPlayerRow.add(extraPlayerYField);
        extraPlayerRow.add(extraPlayerZField);

        extraPlayerPanel.add(extraPlayerRow);
        
        panel.add(extraPlayerPanel);
    }
    
    /*
     * Design settings.
     * 
     */
    
    private JPanel designSettings() {
    	
    	final int DYNAMIC_ROWS = 0;
    	final int GRID_COLUMNS = 1;
    	
    	final int GAP_X = 10;
    	final int GAP_Y = 10;
    	
    	final int PADDING = 10;
    	
        JPanel southWestPanel = new JPanel(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        TitledBorder titledBorder = new TitledBorder("Design");
        titledBorder.setTitleFont(titledBorder.getTitleFont().deriveFont(Font.BOLD));
        
        southWestPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        
        addDesignEntry(southWestPanel);

        addSchematicEntry(southWestPanel);
        
    	return southWestPanel;
    }
    
    private void addDesignEntry(JPanel panel) {
        
    	JPanel designPanel = new JPanel();
    	designPanel.setLayout(new BoxLayout(designPanel, BoxLayout.Y_AXIS));
    	
    	designPanel.add(Box.createVerticalStrut(15));
    	
    	/*
    	
        JLabel designLabel = new JLabel("Design");
        designLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        
        designPanel.add(designLabel);
        designPanel.add(Box.createVerticalStrut(5));
        
        */
        
        designBox = new JComboBox<>();
        designBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        Dimension pref2 = designBox.getPreferredSize();
        designBox.setMaximumSize(new Dimension(pref2.width*4, pref2.height*2));
        
        designBox.removeAllItems();
        for (String design : getDesigns(versionBox.getSelectedItem().toString())) {
            designBox.addItem(design);
        }
        designBox.setSelectedIndex(0);
        
        designPanel.add(designBox);
        
        panel.add(designPanel);
        
        designBox.addActionListener(e -> { // Saves the design in settings. Displays the right panel if the selected design is custom.
        	
        	updatePosFields();
            
            boolean isCustom = designBox.getSelectedItem() != null && designBox.getSelectedItem().toString().equals(Design.CUSTOM);
            
            schematicChooseButton.setEnabled(isCustom);
            schematicShowButton.setEnabled(isCustom);
            schematicSelectedLabel.setText(isCustom ? "No file selected" : "No file needed");
        });
        
        /*
        
        downloadDesignButton = new JButton("Download Design");
        downloadDesignButton.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        downloadDesignButton.setMaximumSize(new Dimension(pref2.width*4, pref2.height*2));
        downloadDesignButton.addActionListener(e -> {
            openInBrowser(RELEASE_DOWNLOAD_URL, "Download Unavailable");
        });
        
        panel.add(downloadDesignButton);
        
        */
    }
    
    private void addSchematicEntry(JPanel panel) {

        JPanel schematicFilePanel = new JPanel();
        schematicFilePanel.setLayout(new BoxLayout(schematicFilePanel, BoxLayout.Y_AXIS));
        
        schematicFilePanel.add(Box.createVerticalStrut(5));
        
        schematicChooseButton = new JButton(".schematic");
        schematicChooseButton.setToolTipText("If you have selected a custom design, please provide a 15x15 chunk .schematic file of your setup.");
        schematicChooseButton.setEnabled(false);
        schematicChooseButton.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        
        schematicSelectedLabel = new JLabel("No file needed");
        schematicSelectedLabel.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        
        schematicShowButton = new JButton("Show");
        schematicShowButton.setToolTipText("Shows a top view of the selected schematic file.");
        schematicShowButton.setEnabled(false);
        schematicShowButton.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        
        schematicFilePanel.add(schematicChooseButton);
        schematicFilePanel.add(Box.createVerticalStrut(5));
        schematicFilePanel.add(schematicSelectedLabel);
        schematicFilePanel.add(Box.createVerticalStrut(20));
        schematicFilePanel.add(schematicShowButton);
        
        panel.add(schematicFilePanel);

        schematicChooseButton.addActionListener(e -> {
        	
            schematicDialog = new FileDialog(frame, "Select .schematic file", FileDialog.LOAD);
            schematicDialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".schematic"));
            schematicDialog.setVisible(true);
            
        });
        
        schematicShowButton.addActionListener(e -> {
        	
        	File schematicFile;
            
            String fileName = schematicDialog.getFile();
            String dirName = schematicDialog.getDirectory();
            if (fileName != null && dirName != null) {
                schematicFile = new File(dirName, fileName);
                schematicSelectedLabel.setText(schematicFile.getName());
            } else {
                JOptionPane.showMessageDialog(
                        frame,
                        "Please select a schematic file first.",
                        "No File Selected",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            try {
                SchematicData data = Schematic.load(schematicFile);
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
    }
    
    /*
     * Setup tab.
     * 
     * It contains entries for time control. The amount of gameticks both for total world time and inherent delay of the setup.
     * Below those there are cells for the desired End pillar coordinates, height and possibly the width.
     * Finally there is a player chunk coordinates entry TODO ?
     */

    private JPanel setupSettings() {
        
    	final int DYNAMIC_ROWS = 0;
    	final int GRID_COLUMNS = 1;
    	
    	final int GAP_X = 10;
    	final int GAP_Y = 10;
    	
    	final int PADDING = 10;
    	
        JPanel southEastPanel = new JPanel(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        TitledBorder titledBorder = new TitledBorder("Setup");
        titledBorder.setTitleFont(titledBorder.getTitleFont().deriveFont(Font.BOLD));
        
        southEastPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        
        addDefaultDelayEntry(southEastPanel);
        
        addEndstoneEntry(southEastPanel);
        
        addWidthEntry(southEastPanel);

        addBedrockEntry(southEastPanel);
        
    	return southEastPanel;
        
    }
    
    private void addDefaultDelayEntry(JPanel panel) {
    	
    	JPanel defaultDelayPanel = new JPanel();
    	defaultDelayPanel.setLayout(new BoxLayout(defaultDelayPanel, BoxLayout.Y_AXIS));
    	
    	defaultDelayPanel.add(Box.createVerticalStrut(6));
    	defaultDelayPanel.add(centeredLabel("Gameticks (Cracking → End Pillar)"));
    	defaultDelayPanel.add(Box.createVerticalStrut(3));
        gameticksField = createNumberField(5);
        defaultDelayPanel.add(gameticksField);
        defaultDelayPanel.add(Box.createVerticalStrut(3));
        
        panel.add(defaultDelayPanel);
    }
    
    private void addEndstoneEntry(JPanel panel) {
    	
    	JPanel endstonePanel = new JPanel();
    	endstonePanel.setLayout(new BoxLayout(endstonePanel, BoxLayout.Y_AXIS));
    	
        JLabel endstoneLabel = centeredLabel("Endstone platform height");
        endstonePanel.add(endstoneLabel);
        endstonePanel.add(Box.createVerticalStrut(3));
        endstoneField = createNumberField(5);
        endstonePanel.add(endstoneField);
        endstonePanel.add(Box.createVerticalStrut(5));
        
        panel.add(endstonePanel);
    }
    
    private void addWidthEntry(JPanel panel) {
    	
    	JPanel widthPanel = new JPanel();
    	widthPanel.setLayout(new BoxLayout(widthPanel, BoxLayout.Y_AXIS));
    	
        JLabel widthLabel = centeredLabel("Pillar width");
        widthPanel.add(widthLabel);
        widthPanel.add(Box.createVerticalStrut(5));
        JPanel widthRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        widthEnabledCheck = new JCheckBox();
        width = new JComboBox<>(new Integer[]{3, 5, 7, 9});
        width.setSelectedIndex(-1);
        width.setMaximumSize(new Dimension(50, 25));
        width.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        width.setAlignmentX(JTextField.CENTER_ALIGNMENT);
        width.setEnabled(false);
        widthEnabledCheck.addActionListener(e -> {
        	width.setEnabled(widthEnabledCheck.isSelected());
        });
        widthRow.add(widthEnabledCheck);
        widthRow.add(width);
        widthPanel.add(widthRow);
        widthPanel.add(Box.createVerticalStrut(12));
        
        panel.add(widthPanel);
    }
    
    private void addBedrockEntry(JPanel panel) {
    	
    	JPanel bedrockPanel = new JPanel();
    	bedrockPanel.setLayout(new BoxLayout(bedrockPanel, BoxLayout.Y_AXIS));
    	
    	bedrockPanel.add(centeredLabel("Bedrock position"));
    	bedrockPanel.add(Box.createVerticalStrut(5));
        JPanel bedrockRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        bedrockXField = createNumberField(4);
        bedrockYField = createNumberField(4);
        bedrockZField = createNumberField(4);
        bedrockXField.putClientProperty("JTextField.placeholderText", "X");
        bedrockYField.putClientProperty("JTextField.placeholderText", "Y");
        bedrockZField.putClientProperty("JTextField.placeholderText", "Z");
        bedrockRow.add(bedrockXField);
        bedrockRow.add(bedrockYField);
        bedrockRow.add(bedrockZField);
        bedrockPanel.add(Box.createVerticalStrut(5));
        bedrockPanel.add(bedrockRow);
        
        panel.add(bedrockPanel);
        
    }
    
    private JPanel createButtonPanel() {
    	
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
    	
        JPanel buttonRow = new JPanel();
        	
    	JButton runButton = new JButton("Run");
        JButton clearButton = new JButton("Clear");
        JButton testButton = new JButton("Test");
        
        testButton.setEnabled(false);
        testButton.setVisible(false);
        
        buttonRow.add(runButton);
        buttonRow.add(clearButton);
        buttonRow.add(testButton);
        
        clearButton.addActionListener(e -> clearClicked());
        testButton.addActionListener(e -> testClicked());
        runButton.addActionListener(e -> runClicked());
        
        devMode.addActionListener(e -> {
            testButton.setEnabled(devMode.isSelected());
            testButton.setVisible(devMode.isSelected());
            });
        
        buttonPanel.add(Box.createVerticalStrut(5));
        buttonPanel.add(new JSeparator());
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(buttonRow);
        
        return buttonPanel;
    }
    
    
    /*
     * Cracker tab.
     * 
     * bla bla bla
     */

    private void createCrackerPanel() {
    	
    	final int PADDING = 10;
    	
        JPanel crackerPanel = new JPanel(new BorderLayout());
        crackerPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        
        crackerPanel.add(getScrollPane(createHopperGrid()));
        
        crackerPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        tabs.addTab("Cracker", crackerPanel);
    }
    
    private JPanel createHopperGrid() {
    	
    	final int TOTAL_CELLS = 16;
    	
    	final int GAP_X = 3;
    	final int GAP_Y = 6;
    	
    	final int PADDING = 40;
    	
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        grid.setMaximumSize(new Dimension(650, 550));
        
        GridBagConstraints gbc = new GridBagConstraints();
        
        gbc.insets = new Insets(GAP_Y, GAP_X, GAP_Y, GAP_X);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        
        for (int i = 0; i < TOTAL_CELLS; i++) {
            gbc.gridx = i % 4;
            gbc.gridy = i / 4;
            
            JPanel cell = new JPanel();
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            JLabel label = new JLabel("Hopper " + (i + 1));
            label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            JTextField field = createNumberField(4);
            field.setAlignmentX(JTextField.CENTER_ALIGNMENT);
            hopperFields.add(field);
            
            field.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    int index = hopperFields.indexOf(field);
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    	
                        if (index < hopperFields.size() - 1) {
                            hopperFields.get(index + 1).requestFocus();
                        }
                        
                        e.consume();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_LEFT && index > 0) {
                        hopperFields.get(index - 1).requestFocus();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_RIGHT && index < hopperFields.size() - 1) {
                        hopperFields.get(index + 1).requestFocus();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_UP && index >= 4) {
                        hopperFields.get(index - 4).requestFocus();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_DOWN && index < hopperFields.size() - 4) {
                        hopperFields.get(index + 4).requestFocus();
                    }
                }
            });
            
            cell.add(label);
            cell.add(Box.createVerticalStrut(5));
            cell.add(field);
            grid.add(cell, gbc);
        }
        
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.add(grid);
        
        return wrapper;
    }
	
	/*
	 * Run action.
     * The following method is called once the user clicks on the "Run" button.
     * If 
     * ...
	 */

    private void runClicked() {
    	
	    try {
	    	
        	UserSettings settings = generateSettings();
            checkRestrictions(settings);
	    	
	        List<Integer> readings = new ArrayList<>();
	        
	        for (JTextField field : hopperFields) {
	            readings.add(Integer.valueOf(field.getText().trim()));
	        }
	        
	        Reversal reversal = new Reversal(readings);
	        reversal.reverseSeed();
            
        	Simulation sim = new Simulation(settings, reversal);
        	sim.simulate();
        	
            resultLabel.setText("Target Seed: " + sim.getTargetSeed());
            
            displaySteps(sim);
	        
	    } catch (NumberFormatException e) {
	    	
	    	resultLabel.setText("Incorrect number format.");
	    	
	        JOptionPane.showMessageDialog(
		            frame,
		            "Please enter valid numbers in all enabled fields.",
		            "Invalid Input",
		            JOptionPane.ERROR_MESSAGE
	        );
	        
	    } catch (IllegalArgumentException e) {
	    	
	    	resultLabel.setText("Incorrect information provided.");	
	    	
	        JOptionPane.showMessageDialog(
		            frame,
		            e.getMessage(),
		            "Invalid Input",
		            JOptionPane.ERROR_MESSAGE
	        );
	        
	    } catch (IOException e) {
	    	
	    	resultLabel.setText(e.getMessage());	
	    	
	        JOptionPane.showMessageDialog(
		            frame,
		            e.getMessage(),
		            "Invalid Input",
		            JOptionPane.ERROR_MESSAGE
	        );
	        
	    } catch (RuntimeException e) {
	    	
	        resultLabel.setText(e.getMessage());
	        
            JOptionPane.showMessageDialog(
                    frame,
                    "Fatal failure. Avoid chunk population and try again.",
                    "Attempt failure",
                    JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
	    } 
    }
    
    private void checkRestrictions(UserSettings settings) {
    	
        if (settings.bedrockPos().y() - settings.endstoneHeight() < 7) {
            throw new IllegalArgumentException("End Pillar can't be that short.");
        }
        
        if (settings.bedrockPos().y() - settings.endstoneHeight() > 38) {
            throw new IllegalArgumentException("End Pillar can't be that tall.");
        }
        
    }
    
    private void displaySteps(Simulation sim) {
    	
        JPanel stepsPanel = new JPanel();
        stepsPanel.setLayout(new BoxLayout(stepsPanel, BoxLayout.Y_AXIS));
        
        stepsPanel.add(new JLabel("Please follow the next steps:"));
        
        stepsPanel.add(Box.createVerticalStrut(10));
        
        stepsPanel.add(new JSeparator());
        
        addDelay(stepsPanel, sim.getGametickDelay());
        
        addAdvance(stepsPanel, sim.getAdvanceTimes());
        
        
        JOptionPane.showMessageDialog(
            frame,
            stepsPanel,
            "Success!",
            JOptionPane.PLAIN_MESSAGE
        );
    }
    
    private void addDelay(JPanel panel, int delay) {
    	
        panel.add(Box.createVerticalStrut(5));
    	
    	int items = delay / 8;
    	int reducedDelay = delay % 8;

        int[] delayLevers = {1, 2, 4};
        String message = new String();

        for (int lever : delayLevers) {
            if ((reducedDelay & lever) != 0) {
                if (message.length() > 0) {
                    message += (", ");
                }
                message += lever;
            }
        }

        if (message.length() == 0) {
            message += " none";
        }
        
        panel.add(Box.createVerticalStrut(5));
        
        panel.add(new JLabel("Add " + items + " items to the dropper."));
        
        panel.add(Box.createVerticalStrut(5));
        
        panel.add(new JLabel("Flick the delay levers: " + message + "."));
        
        resultLabel.setText(resultLabel.getText() + " | D: " + message + " | I: " + items);
    }
    
    private void addAdvance(JPanel panel, int advance) {

        int[] advanceLevers = {1, 2, 4, 8, 16, 32, 64, 128};
        String message = new String();

        for (int lever : advanceLevers) {
            if ((advance & lever) != 0) {
                if (message.length() > 0) {
                    message += (", ");
                }
                message += lever;
            }
        }

        if (message.length() == 0) {
            message += " none";
        }
        
        panel.add(Box.createVerticalStrut(5));

        panel.add(new JLabel("Flick the advancer levers: " + message + "."));
        resultLabel.setText(resultLabel.getText() + " | A: " + message);
    }
    
    /*
     * Clear action.
     * 
     * The method below is called whenever the user decides to clear every entry in both the Setup and the Cracker tab.
     * It displays a window with a warning message and and requires confirmation from the user.
     */
    
    private void clearClicked() {
    	
    	int tabIndex = tabs.getSelectedIndex();
        
        int response = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to clear all fields in this tab?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION
        );
        if (response != JOptionPane.YES_OPTION) {
            return;
        }
        if (tabIndex == 2) { // Clears the hopper reading entries.
            for (JTextField field : hopperFields) {
                field.setText("");
            }
        } else if (tabIndex == 1) { // Clears the Setup entries.
            gameticksField.setText("");
            endstoneField.setText("");
            width.setSelectedIndex(-1);
            bedrockXField.setText("");
            bedrockYField.setText("");
            bedrockZField.setText("");
        }
        
        resultLabel.setText("Cleared"); // Shows a message in the result label.
    }
    
    /*
     * Test action.
     * bla bla bla
     */
    
    private void testClicked() {
    	
    	int tabIndex = tabs.getSelectedIndex();
    	
    	if (tabIndex == 2) {
    		
    		Random testRandom = new Random();
    		
            for (JTextField field : hopperFields) {
                field.setText(Integer.toString(testRandom.nextInt(16)));
            }
    		
    	} else if (tabIndex == 1){
    		
            bedrockXField.setText("239");
            bedrockYField.setText("15");
            bedrockZField.setText("-41");
            gameticksField.setText("1562");
            endstoneField.setText("8");
            
    	}
    	
    }
    
	/*
	 * Read the values the user has entered and return a UserSettings record.
	 * 
	 * We consider -0 values for x and z coordinates for the bedrockPos entry. It's overwritten by -16, a valid integer, as both will behave as any negative 16 multiple in the simulation.
	 * numPlayers is defaulted to 1 in case the user doesn't mark the multiplayer check box. (Only one player in singleplayer worlds)
	 * pillarWidth is defaulted to 0 in case the user chooses not to force a particular width for the pillar. 0 is arbitrary and will not have an effect later in the simulation.
	 */
    
    private UserSettings generateSettings() throws IOException {
    			
		String version = versionBox.getSelectedItem().toString();
		String design = designBox.getSelectedItem().toString();
    			
		boolean multiplayer = multiplayerCheck.isSelected();
		boolean forceWidth = widthEnabledCheck.isSelected();
		boolean mobSpawning = !(
				mobSwitches[0].isSelected() && 
        		mobSwitches[1].isSelected() && 
        		mobSwitches[2].isSelected() && 
        		mobSwitches[3].isSelected());
    			
		Map<String,Boolean> switches = Map.of(
		    "Hostile", mobSwitches[0].isSelected(),
		    "Passive", mobSwitches[1].isSelected(),
		    "Water", mobSwitches[2].isSelected(),
		    "Ambient", mobSwitches[3].isSelected()
		);
		
		File schematicFile = !design.equals(Design.CUSTOM) || !mobSpawning ? null : new File(schematicDialog.getDirectory(), schematicDialog.getFile());
    			
		Vec3i bedrockPos = new Vec3i(
				bedrockXField.getText().trim().equals("-0") ? -16 : Integer.parseInt(bedrockXField.getText().trim()),
				Integer.parseInt(bedrockYField.getText().trim()),
				bedrockZField.getText().trim().equals("-0") ? -16 : Integer.parseInt(bedrockZField.getText().trim()));	
		
		
		Vec3i controlPlayerPos = !design.equals(Design.CUSTOM) || !mobSpawning ? null : new Vec3i(
	            Integer.parseInt(controlPlayerXField.getText().trim()),
	            Integer.parseInt(controlPlayerYField.getText().trim()),
	            Integer.parseInt(controlPlayerZField.getText().trim()));
		
		Vec3i extraPlayerPos = !design.equals(Design.CUSTOM) || !mobSpawning || !multiplayer ? null : new Vec3i(
            Integer.parseInt(extraPlayerXField.getText().trim()),
            Integer.parseInt(extraPlayerYField.getText().trim()),
            Integer.parseInt(extraPlayerZField.getText().trim()));
    			
		int renderDistance = renderDistanceSlider.getValue();
		int numPlayers = (multiplayerCheck.isSelected()) ? Integer.parseInt(playerNumberField.getText().trim()) : 1;
		int defaultGameticks = Integer.parseInt(gameticksField.getText().trim());
		int endstoneHeight = Integer.parseInt(endstoneField.getText().trim());
		int pillarWidth = (widthEnabledCheck.isSelected()) ? (Integer) width.getSelectedItem() : 0;
    	
    	return new UserSettings(
    			version, 
    			design, 
    			multiplayer, 
    			forceWidth, 
    			mobSpawning, 
    			switches, 
    			schematicFile, 
    			bedrockPos, 
    			controlPlayerPos, 
    			extraPlayerPos, 
    			renderDistance, 
    			numPlayers, 
    			defaultGameticks, 
    			endstoneHeight, 
    			pillarWidth);
    }

    private void updatePosFields() {

        boolean multiplayer = multiplayerCheck.isSelected();

        boolean allMobswitches =
                mobSwitches[0].isSelected() &&
                mobSwitches[1].isSelected() &&
                mobSwitches[2].isSelected() &&
                mobSwitches[3].isSelected();

        Object selected = designBox.getSelectedItem();
        boolean custom = selected != null && selected.toString().equals(Design.CUSTOM);

        controlPlayerXField.setEnabled(custom && !allMobswitches);
        controlPlayerYField.setEnabled(custom && !allMobswitches);
        controlPlayerZField.setEnabled(custom && !allMobswitches);

        extraPlayerXField.setEnabled(custom && !allMobswitches && multiplayer);
        extraPlayerYField.setEnabled(custom && !allMobswitches && multiplayer);
        extraPlayerZField.setEnabled(custom && !allMobswitches && multiplayer);
    }

    public List<String> getDesigns(String version) {
        List<String> matches = new ArrayList<>();

        for (DesignEntry design : Design.designs) {
            List<String> versions = design.versions();
            boolean versionMatches = (versions == null) || versions.contains(version);

            if (versionMatches) {
                matches.add((String) design.name());
            }

        }

        return matches;
    }
    
    /*
     * Scroll panel.
     * 
     * The method below will create and return a scroll pane from a given panel.
     */
    
    private JScrollPane getScrollPane(JPanel panel) {
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        return scroll;
    }
    
    /*
     * Wrap panel.
     * 
     * This will put a given panel inside another one
     */
    
    private JPanel wrapPanel(JPanel panel, int maxX, int maxY) {
    	JPanel wrapper = new JPanel();
    	wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));

        panel.setMaximumSize(new Dimension(maxX, maxY)); // your "max size"
        wrapper.add(panel);

        return wrapper;
    }
    
    /*
     * Dynamic font size.
     * 
     * This method will scale the font accordingly to the window size. The method below applies the change recursively along every container.
     */
    
    private void updateFontSizes() {
    	
        int width = frame.getWidth();
        int height = frame.getHeight();
        float base = Math.min(width, height) / 600f;
        float scaleFactor = Math.max(0.75f, Math.min(1.10f, base));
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
    
    /*
     * External links.
     * 
     * The following methods manage external links.
     * The first one creates blue labels containing the desired display text, associated to a URL.
     * The second method is called whenever the user clicks on the label, it will try opening the URL on the default web browser.
     * The third method will offer alternative ways of accessing the URL if the web browser doesn't open.
     */
    
    private JLabel createLinkLabel(String text, String url) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.CYAN.darker());
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openInBrowser(url, "Open Link");

            }
        });

        return label;
    }

    private void openInBrowser(String url, String title) {
        if (!Desktop.isDesktopSupported()) {
            showOpenFallback(title, "Desktop browsing is not supported on this system.", url);
            return;
        }
        Desktop desktop = Desktop.getDesktop();
        if (!desktop.isSupported(Desktop.Action.BROWSE)) {
            showOpenFallback(title, "Desktop browsing is not supported on this system.", url);
            return;
        }
        try {
            desktop.browse(new URI(url));
        } catch (IOException | URISyntaxException | UnsupportedOperationException ex) {
            showOpenFallback(title, "Failed to open the link.", url);
        }
    }

    private void showOpenFallback(String title, String reason, String url) {
        try {
            Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(new StringSelection(url), null);
            JOptionPane.showMessageDialog(
                frame,
                reason + "\nThe URL was copied to your clipboard:\n" + url,
                title,
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                frame,
                reason + "\nPlease open this URL manually:\n" + url,
                title,
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
    
    /*
     * TODO
     */

    private JLabel centeredLabel(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        return label;
    }

    private static JTextField createNumberField(int columns) {
        JTextField field = new JTextField(columns);
        field.setHorizontalAlignment(JTextField.CENTER);

        Dimension pref = field.getPreferredSize();
        field.setMaximumSize(new Dimension(pref.width*3, pref.height*4));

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

}
