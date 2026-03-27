package com.cracker;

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

	private JCheckBox multiplayerCheck;
	private JCheckBox savestateCheck;

	private JTextField playerNumberField;

	private JTextField controlPlayerXField;
	private JTextField controlPlayerYField;
	private JTextField controlPlayerZField;

	private JTextField extraPlayerXField;
	private JTextField extraPlayerYField;
	private JTextField extraPlayerZField;

	private JLabel playerNumberLabel;
	private JLabel playerLocalCoordsLabel;
	private JLabel extraPlayerLocalCoordsLabel;
	private JLabel schematicFileSelectLabel;

	private JPanel extraPlayerRow;
	private JPanel schematicFileRow;
	private JPanel mobSwitchPanel;

	private JSlider renderDistanceSlider;
	private JButton downloadDesignButton;

	private File schematicFile;
	private static final String RELEASE_DOWNLOAD_URL = "https://github.com/OWNER/REPO/releases/latest";

	private JCheckBox widthEnabledCheck;

	// Setup panel

	private JTextField gameticksField;
	private JTextField initialTickField;
	private JLabel initialTickLabel;

	private JTextField endstoneField;
	private JTextField width;

	private JTextField bedrockXField;
	private JTextField bedrockYField;
	private JTextField bedrockZField;

	private JTextField playerChunkXField;
	private JTextField playerChunkYField;
	private JTextField playerChunkZField;

	// Cracker panel

	private final List<JTextField> hopperFields = new ArrayList<>();

	private JLabel resultLabel;
	private JButton runButton;
    
    /*
     * show()
     * This method starts the program.
     */

    public void show() {
    	
        frame = new JFrame("Bedrock Item RNG"); // TODO (The name)
        
        URL iconUrl = App.class.getResource("/icon.png"); // Bedrock icon.
        frame.setIconImage(Toolkit.getDefaultToolkit().getImage(iconUrl));
        
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        tabs = new JTabbedPane();
        
        // Panel creation.

        createInfoPanel();
        createSettingsPanel();
        createSetupPanel();
        createCrackerPanel();

        resultLabel = new JLabel(" "); // Loads the result label and sets it blank.
        resultLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(tabs, BorderLayout.CENTER);
        mainPanel.add(resultLabel, BorderLayout.SOUTH);

        frame.setContentPane(mainPanel);
        frame.setSize(580, 500);
        frame.setResizable(true);
        
        frame.addComponentListener(new ComponentAdapter() { // Notify the program the window size has changed.
            @Override
            public void componentResized(ComponentEvent e) { 
                updateFontSizes();
            }
        });
        
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    
    /* 
     * Information tab.
     * 
     * It contains a welcome message, a YouTube link to the tutorial on the usage, a GitHub link to the public repository, a credit section with more links, and a Developer Mode checkbox.
     * The Developer Mode will display a test button in both Settings and Cracker tabs that will automatically fill the inputs with randomly generated working values. TODO
     */

    private void createInfoPanel() {
    	
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        infoPanel.add(createInfoNorth(), BorderLayout.NORTH);
        infoPanel.add(createInfoSouth(), BorderLayout.SOUTH);
        
        tabs.addTab("Info", infoPanel);
        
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
        
        devMode = new JCheckBox("Developer Mode");
        
        southPanel.add(devMode);
        
        southPanel.add(Box.createVerticalStrut(6));
        
        addCredits(southPanel);
        
        return southPanel;
    }
    
    private void addCredits(JPanel panel) {
    	
        panel.add(new JSeparator());
        
        panel.add(Box.createVerticalStrut(6));

        JLabel creditTitle = new JLabel("Credits");
        creditTitle.setFont(creditTitle.getFont().deriveFont(creditTitle.getFont().getStyle() | java.awt.Font.BOLD));
        panel.add(creditTitle);

        panel.add(Box.createVerticalStrut(6));
        
        List<String[]> creditList = List.of(
        	    new String[]{"Estolit - Documentation and development", "https://github.com/Estolit/"},
        	    new String[]{"Kittycat7J - Logger and development", "https://github.com/Kittycat7J"},
        	    new String[]{"Matthew Bolan - LattiCG", "https://github.com/mjtb49"}
        	);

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
    	
        JPanel settingsPanel = new JPanel();
        settingsPanel.setLayout(new BoxLayout(settingsPanel, BoxLayout.X_AXIS));
        
        settingsPanel.add(createSettingsLeft());
        settingsPanel.add(createSettingsRight());

        JScrollPane settingsScroll = getScrollPane(settingsPanel);
        
        tabs.addTab("Settings", settingsScroll);
    }
    
    private JPanel createSettingsLeft() {
    	
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        addVersionEntry(leftPanel);

        addPlayersEntry(leftPanel);
        
        addMultiplayerEntry(leftPanel);
        
        addRenderDistanceSlider(leftPanel);
        
        addMobSwitchPanel(leftPanel);
        
        addSavestateEntry(leftPanel);
        
        addSchematicEntry(leftPanel);

        addDesignEntry(leftPanel);
        
    	return leftPanel;
    }
    
    private void addVersionEntry(JPanel panel) {
        JLabel versionLabel = new JLabel("Game Version");
        versionLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(versionLabel);
        panel.add(Box.createVerticalStrut(5));
        
        versionBox = new JComboBox<>(new String[]{"1.5", "1.6", "1.7", "1.8"}); // TODO
        versionBox.setSelectedIndex(0);
        versionBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        Dimension pref = versionBox.getPreferredSize();
        versionBox.setMaximumSize(new Dimension(pref.width*2, pref.height*2));
        panel.add(versionBox);
        
        versionBox.addActionListener(e -> { // If the version changes, render distance slider maximum value and designs may vary.
            Object selected = versionBox.getSelectedItem();
            assert selected != null;
            Settings.gameVersion = selected.toString();

            if (Settings.gameVersion.equals("1.8")) {
                renderDistanceSlider.setMaximum(32);
            } else {
                renderDistanceSlider.setMaximum(16);

                if (renderDistanceSlider.getValue() > 16) {
                    renderDistanceSlider.setValue(16);
                }
            }

            designBox.removeAllItems();
            for (String design : getDesigns(Settings.gameVersion, savestateCheck.isSelected())) {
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
    
    private void addPlayersEntry(JPanel panel) {
        playerNumberLabel = new JLabel("Number of Extra Players");
        playerNumberLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(playerNumberLabel);
        playerNumberField = createNumberField(4);
        panel.add(Box.createVerticalStrut(5));
        panel.add(playerNumberField);
        playerNumberField.setEnabled(false);
        playerNumberField.setVisible(false);
        playerNumberLabel.setVisible(false);
        
        playerNumberField.addActionListener(e -> {
            if (!playerNumberField.getText().isEmpty()) {
                Settings.numPlayers = Integer.parseInt(playerNumberField.getText().trim()); // Save the number of players in settings.
            }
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
               if (!playerNumberField.getText().isEmpty()) {
                   Settings.numPlayers = Integer.parseInt(playerNumberField.getText().trim()) + 1;
                   if (Settings.numPlayers < 2) {
                       Settings.numPlayers = 2;
                   }
                   if (Settings.numPlayers > 2) {
                       extraPlayerLocalCoordsLabel.setText("Extra Players Local Chunk Coords");
                   } else {
                       extraPlayerLocalCoordsLabel.setText("Extra Player Local Chunk Coords");
                   }

               } else {
                   Settings.numPlayers = 2;
                   extraPlayerLocalCoordsLabel.setText("Extra Player Local Chunk Coords");

               }
           }

       });
    }
    
    private void addMultiplayerEntry(JPanel panel) {
        multiplayerCheck = new JCheckBox("Multiplayer");
        multiplayerCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(multiplayerCheck);
        
        multiplayerCheck.addActionListener(e -> { // Show or hide player number field and label.
            boolean enabled = multiplayerCheck.isSelected();

            playerNumberField.setEnabled(enabled);
            playerNumberField.setVisible(enabled);

            playerNumberLabel.setVisible(enabled);

            extraPlayerLocalCoordsLabel.setEnabled(enabled);
            extraPlayerLocalCoordsLabel.setVisible(enabled);
            extraPlayerRow.setEnabled(enabled);
            extraPlayerRow.setVisible(enabled);
            
            Settings.multiplayer = enabled; // Update Settings
            if (enabled) {
                playerLocalCoordsLabel.setText("Controlling Player Local Chunk Coords");

            } else {
                Settings.numPlayers = 1;
                playerLocalCoordsLabel.setText("Player Local Chunk Coords");
            }
        });
    }
    
    private void addRenderDistanceSlider(JPanel panel) {
    	
        JLabel renderDistanceLabel = new JLabel("Render Distance: " + "16");
        renderDistanceLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(renderDistanceLabel);
        
        renderDistanceSlider = new JSlider(1, 16, 16);
        renderDistanceSlider.setMinorTickSpacing(1);
        renderDistanceSlider.setPaintTicks(true);
        renderDistanceSlider.setPaintLabels(true);
        renderDistanceSlider.setAlignmentX(JSlider.CENTER_ALIGNMENT);
        renderDistanceSlider.setMaximumSize(new Dimension(200, 60));
        
        renderDistanceSlider.addChangeListener(e -> {
            int value = renderDistanceSlider.getValue();
            Settings.renderDistance = value; // Save the value in settings.
            renderDistanceLabel.setText("Render distance: " + String.valueOf(value)); // Update the displayed value over the slider.
        });

        panel.add(renderDistanceSlider);
    }
    
    private void addMobSwitchPanel(JPanel panel) {
        mobSwitchPanel = new JPanel();
        mobSwitchPanel.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        mobSwitchPanel.setLayout(new BoxLayout(mobSwitchPanel, BoxLayout.Y_AXIS));
        mobSwitchPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel mobSwitchLabel = new JLabel("Mob Switches");
        mobSwitchLabel.setFont(mobSwitchLabel.getFont().deriveFont(mobSwitchLabel.getFont().getStyle() | java.awt.Font.BOLD));
        mobSwitchPanel.add(mobSwitchLabel);

        String[] mobs = {"Hostile", "Passive", "Ambient", "Water"}; // Checkboxes.
        for (String mob : mobs) {
            JCheckBox checkBox = new JCheckBox(mob);
            checkBox.addActionListener(e -> { // Toggle the total world time entry in the Setup tab dynamically.
                updateMobSwitches();
                if (Objects.equals(checkBox.getText(), "Passive")) {
                    System.out.println("Passive mob switch toggled: " + checkBox.isSelected());
                    initialTickField.setVisible(!checkBox.isSelected());
                    initialTickField.setEnabled(!checkBox.isSelected());
                    initialTickLabel.setVisible(!checkBox.isSelected());
                    initialTickField.setEnabled(!checkBox.isSelected());
                }
            });
            mobSwitchPanel.add(checkBox);
        }

        panel.add(mobSwitchPanel);
    }
    
    private void addSavestateEntry(JPanel panel) {
        savestateCheck = new JCheckBox("Use Savestates");
        savestateCheck.setSelected(true);
        savestateCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(savestateCheck);
        
        savestateCheck.addActionListener(e -> { // If the savestate checkbox is marked designs will change.
            Object selected = versionBox.getSelectedItem();
            if (selected != null && !selected.toString().isEmpty()) {

                List<String> designs = getDesigns(Objects.requireNonNull(versionBox.getSelectedItem()).toString(), savestateCheck.isSelected());
                designBox.removeAllItems();
                for (String design : designs) {
                    designBox.addItem(design);
                }
                designBox.setSelectedIndex(0);
            }
        });
    }
    
    private void addSchematicEntry(JPanel panel) {
        schematicFileSelectLabel = centeredLabel("15x15 chunk .schematic for custom design");
        schematicFileSelectLabel.setVisible(false);
        schematicFileSelectLabel.setEnabled(false);
        schematicFileRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        JButton schematicChooseButton = new JButton("Choose .schematic");
        JLabel schematicSelectedLabel = new JLabel("No file selected");
        schematicFileRow.add(schematicChooseButton);
        schematicFileRow.add(schematicSelectedLabel);
        schematicFileRow.setVisible(false);
        schematicFileRow.setEnabled(false);

        schematicChooseButton.addActionListener(e -> {
            FileDialog dialog = new FileDialog(frame, "Select .schematic file", FileDialog.LOAD);
            dialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".schematic"));
            dialog.setVisible(true);
            String fileName = dialog.getFile();
            String dirName = dialog.getDirectory();
            if (fileName != null && dirName != null) {
                schematicFile = new File(dirName, fileName);
                schematicSelectedLabel.setText(schematicFile.getName());
            }
        });
        
        panel.add(Box.createVerticalStrut(3));
        panel.add(schematicFileSelectLabel);
        panel.add(schematicFileRow);
    }
    
    private void addDesignEntry(JPanel panel) {
        designBox = new JComboBox<>();
        designBox.setSelectedIndex(-1);
        designBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        Dimension pref2 = designBox.getPreferredSize();
        designBox.setMaximumSize(new Dimension(pref2.width*4, pref2.height*2));
        panel.add(Box.createVerticalStrut(3));
        panel.add(designBox);
        
        designBox.removeAllItems();
        for (String design : getDesigns(Settings.gameVersion, savestateCheck.isSelected())) {
            designBox.addItem(design);
        }
        designBox.setSelectedIndex(0);
        
        downloadDesignButton = new JButton("Download Design");
        downloadDesignButton.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        downloadDesignButton.setMaximumSize(new Dimension(pref2.width*4, pref2.height*2));
        downloadDesignButton.addActionListener(e -> {
            openInBrowser(RELEASE_DOWNLOAD_URL, "Download Unavailable");
        });
        
        panel.add(downloadDesignButton);
    }

    /*
     * 
     */
    
    private JPanel createSettingsRight() {

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        
        rightPanel.setVisible(false);
        rightPanel.setEnabled(false);

        addControlPlayer(rightPanel);
        
        addExtraPlayer(rightPanel);
        
        designBox.addActionListener(e -> { // Saves the design in settings. Displays the right panel if the selected design is custom.
            Object selected = designBox.getSelectedItem();
            if (selected != null && !selected.toString().isEmpty()) {
                Settings.design = selected.toString();
            }
            // only show left panel if custom design is selected
            boolean isCustom = selected != null && selected.toString().equals("custom");
            
            rightPanel.setVisible(isCustom);
            rightPanel.setEnabled(isCustom);
            savestateCheck.setVisible(!isCustom);
            savestateCheck.setEnabled(!isCustom);
            schematicFileSelectLabel.setVisible(isCustom);
            schematicFileSelectLabel.setEnabled(isCustom);
            schematicFileRow.setVisible(isCustom);
            schematicFileRow.setEnabled(isCustom);
            downloadDesignButton.setVisible(!isCustom);
            downloadDesignButton.setEnabled(!isCustom);
        });

    	return rightPanel;
    }
    
    private void addControlPlayer(JPanel panel) {
    	
        JPanel controlPlayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        controlPlayerXField = createNumberField(4);
        controlPlayerYField = createNumberField(4);
        controlPlayerZField = createNumberField(4);
        
        playerLocalCoordsLabel = centeredLabel("Player Local Chunk Coords"); // TODO
        panel.add(playerLocalCoordsLabel);

        controlPlayerRow.add(new JLabel("X"));
        controlPlayerRow.add(controlPlayerXField);
        controlPlayerRow.add(new JLabel("Y"));
        controlPlayerRow.add(controlPlayerYField);
        controlPlayerRow.add(new JLabel("Z"));
        controlPlayerRow.add(controlPlayerZField);

        panel.add(controlPlayerRow);
    }
    
    private void addExtraPlayer(JPanel panel) {
        extraPlayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        extraPlayerXField = createNumberField(4);
        extraPlayerYField = createNumberField(4);
        extraPlayerZField = createNumberField(4);
        
        extraPlayerLocalCoordsLabel = centeredLabel("Extra Player Local Chunk Coords");
        panel.add(extraPlayerLocalCoordsLabel);

        extraPlayerRow.add(new JLabel("X"));
        extraPlayerRow.add(extraPlayerXField);
        extraPlayerRow.add(new JLabel("Y"));
        extraPlayerRow.add(extraPlayerYField);
        extraPlayerRow.add(new JLabel("Z"));
        extraPlayerRow.add(extraPlayerZField);

        panel.add(extraPlayerRow);
        extraPlayerLocalCoordsLabel.setVisible(false);
        extraPlayerLocalCoordsLabel.setEnabled(false);
        extraPlayerRow.setVisible(false);
        extraPlayerRow.setEnabled(false);
    }
    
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
     * Setup tab.
     * It contains entries for time control. The amount of gameticks both for total world time and inherent delay of the setup.
     * Below those there are cells for the desired End pillar coordinates, height and possibly the width.
     * Finally there is a player chunk coordinates entry TODO ?
     */

    private void createSetupPanel() {
    	
        JPanel setupPanel = new JPanel();
        setupPanel.setLayout(new BoxLayout(setupPanel, BoxLayout.Y_AXIS));
        
        addDefaultDelayEntry(setupPanel);
        
        addWorldTimeEntry(setupPanel);
        
        addEndstoneEntry(setupPanel);
        
        addWidthEntry(setupPanel);

        addBedrockEntry(setupPanel);
        
        addPlayerChunkEntry(setupPanel);
        
        createButtonPanel(setupPanel, "setupTab");
        
        tabs.addTab("Setup", setupPanel);
        
    }
    
    private void addDefaultDelayEntry(JPanel panel) {
    	panel.add(Box.createVerticalStrut(6));
        panel.add(centeredLabel("Gameticks (Cracking → End Pillar)"));
        panel.add(Box.createVerticalStrut(3));
        gameticksField = createNumberField(5);
        panel.add(gameticksField);
        panel.add(Box.createVerticalStrut(3));
    }
    
    private void addWorldTimeEntry(JPanel panel) {
        initialTickLabel = centeredLabel("Total world ticks modulus 400");
        panel.add(initialTickLabel);
        panel.add(Box.createVerticalStrut(3));
        initialTickField = createNumberField(5);
        initialTickField.setToolTipText("Passive mobs spawn every 400 ticks synced to the total world ticks.\nIf you cant detirmine the total world time to % 400 accuracy you need make a passive switch");
        panel.add(initialTickField);
        panel.add(Box.createVerticalStrut(3));
    }
    
    private void addEndstoneEntry(JPanel panel) {
        JLabel endstoneLabel = centeredLabel("Endstone platform height");
        panel.add(endstoneLabel);
        panel.add(Box.createVerticalStrut(3));
        endstoneField = createNumberField(5);
        panel.add(endstoneField);
        panel.add(Box.createVerticalStrut(5));
    }
    
    private void addWidthEntry(JPanel panel) {
        JLabel widthLabel = centeredLabel("Pillar width");
        panel.add(widthLabel);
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
    }
    
    private void addBedrockEntry(JPanel panel) {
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
    }
    
    private void addPlayerChunkEntry(JPanel panel) {
        playerChunkXField = createNumberField(4);
        playerChunkYField = createNumberField(4);
        playerChunkZField = createNumberField(4);
        final JLabel playerChunkLabel = centeredLabel("Player Chunk Coords");
        playerChunkLabel.setToolTipText("The chunk coordinates where the controll panel is built");
        panel.add(playerChunkLabel);
        JPanel playerChunkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        playerChunkRow.add(new JLabel("X"));
        playerChunkRow.add(playerChunkXField);
        playerChunkRow.add(new JLabel("Y"));
        playerChunkRow.add(playerChunkYField);
        playerChunkRow.add(new JLabel("Z"));
        playerChunkRow.add(playerChunkZField);
        panel.add(Box.createVerticalStrut(5));
        panel.add(playerChunkRow);
    }
    
    private void createButtonPanel(JPanel panel, String tab) {
    	
        JPanel buttonPanel = new JPanel();
        
        JButton clearButton = new JButton("Clear");
        
        JButton testButton = new JButton("Test");
        
        testButton.setEnabled(false);
        testButton.setVisible(false);
        
        if ("setupTab".equals(tab)) {

            buttonPanel.add(clearButton);
            buttonPanel.add(testButton);
            
            clearButton.addActionListener(e -> clearClicked(tab));
            testButton.addActionListener(e -> testClicked(tab));
            
        } else if ("crackerTab".equals(tab)){

            runButton = new JButton("Run");
            runButton.setEnabled(false);
            
            JButton crackButton = new JButton("Crack");
            
            buttonPanel.add(runButton);
            buttonPanel.add(crackButton);
            buttonPanel.add(clearButton);
            buttonPanel.add(testButton);
            
            clearButton.addActionListener(e -> clearClicked(tab));
            testButton.addActionListener(e -> testClicked(tab));
            runButton.addActionListener(e -> runClicked());
            crackButton.addActionListener(e -> crackClicked());

        }
        
        devMode.addActionListener(e -> {
            testButton.setEnabled(devMode.isSelected());
            testButton.setVisible(devMode.isSelected());
        });
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    
    /*
     * Cracker tab.
     * bla bla bla
     */

    private void createCrackerPanel() {
    	
        JPanel crackerPanel = new JPanel(new BorderLayout(10, 10));
        crackerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createGrid(crackerPanel);
        
        createButtonPanel(crackerPanel, "crackerTab");

        tabs.addTab("Cracker", crackerPanel);
    }
    
    private void createGrid(JPanel panel) {
    	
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
            
            panel.add(grid, BorderLayout.CENTER);
        }
    }
    
    /*
     * Crack action.
     * The following method is called once the user clicks on the "Crack" button.
     * If the hopper readings are valid, the program will use the tool LattiCG in an attempt of reversing the world random seed at the moment the hoppers have not yet attempted to pull items.
     * If LattiCG isn't able to reverse the seed, the result label will display that no seed has been found.
     */
    
	private void crackClicked() {
		
	    try {
	    	
	        List<Integer> readings = new ArrayList<>();
	        for (JTextField field : hopperFields) {
	            readings.add(Integer.valueOf(field.getText().trim()));
	        }
	        
	        Cracker.crackSeed(readings);
	        
	        resultLabel.setText("Cracked Seed: " + Cracker.cracked);
	        
	        runButton.setEnabled(true); // Once the seed has been reversed, the user will be able to run the simulation and perform the attempt.
	        
	    } catch (NumberFormatException e) {
	        JOptionPane.showMessageDialog(
	            frame,
	            "Please enter valid numbers in all fields (Cracker)",
	            "Invalid Input",
	            JOptionPane.ERROR_MESSAGE
	        );
	    } catch (RuntimeException e) {
	        resultLabel.setText("No seed found");
	        runButton.setEnabled(false); // If no seed is found, the run button is disabled again, in case the program had previously successfully reversed another seed.
	    }
	}
	
	/*
	 * Run action.
	 * 
	 */

    private void runClicked() {
    	
        updatePosFields();
        
        if (!loadSchematic()) { return; }
        
        try {
        	
            Settings.initialTick = Integer.parseInt(initialTickField.getText().trim()) % 400;
            
            int gameticks = Integer.parseInt(gameticksField.getText().trim());
            
            Cracker.pillarData pData = getPillarData();
            
            Cracker.run(gameticks, pData);
            
            resultLabel.setText("Target Seed: " + Cracker.target);
            
            displaySteps();
            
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
    
    private boolean loadSchematic() {
    	
    	boolean ableToLoad = true;
    	
        if (Settings.design.contains("custom") && (Settings.mobSwitches != null ? Settings.mobSwitches.size() < 4 : true) /* no need for heightmap if no mob spawning */) {
            if (schematicFile != null) {
                Designs.loadHeightmap(schematicFile,"custom");
                
            } else if (!new File(Settings.design + "_" + Settings.gameVersion + ".json").isFile()) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please upload a schematic",
                    "No Input Schematic",
                    JOptionPane.ERROR_MESSAGE
                );
                ableToLoad = false;
            }
        }
        return ableToLoad;
    }
    
    private Cracker.pillarData getPillarData() {
    	
    	// Negative zero consideration.
    	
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
        
        // Pillar width management.
        
        int pillarWidth = -1;
        
        boolean forceWidth = widthEnabledCheck.isSelected();
        
        if (forceWidth) {
        	pillarWidth = Integer.parseInt(width.getText());
        }
    	
    	return new Cracker.pillarData(x, z, pillarHeight, pillarWidth, forceWidth);
    }
    
    private void displaySteps() {
    	
        JPanel stepsPanel = new JPanel();
        stepsPanel.setLayout(new BoxLayout(stepsPanel, BoxLayout.Y_AXIS));
        
        stepsPanel.add(new JLabel("Please follow the next steps:"));
        
        stepsPanel.add(Box.createVerticalStrut(10));
        
        stepsPanel.add(new JSeparator());
        
        addDelay(stepsPanel);
        
        addAdvance(stepsPanel);
        
        
        JOptionPane.showMessageDialog(
            frame,
            stepsPanel,
            "Success!",
            JOptionPane.PLAIN_MESSAGE
        );
    }
    
    private void addDelay(JPanel panel) {
    	
        panel.add(Box.createVerticalStrut(5));
    	
    	int items = Simulation.gametickDelay / 8;
    	int reducedDelay = Simulation.gametickDelay % 8;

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
    
    private void addAdvance(JPanel panel) {

        int[] advanceLevers = {1, 2, 4, 8, 16, 32, 64, 128};
        String message = new String();

        for (int lever : advanceLevers) {
            if ((Simulation.advanceTimes & lever) != 0) {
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
     * The method below is called whenever the user decides to clear every entry in both the Setup and the Cracker tab.
     * It displays a window with a warning message and and requires confirmation from the user.
     */
    
    private void clearClicked(String tab) {
        
        int response = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to clear all fields in this tab?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION
        );
        if (response != JOptionPane.YES_OPTION) {
            return;
        }
        if ("crackerTab".equals(tab)) { // Clears the hopper reading entries.
            for (JTextField field : hopperFields) {
                field.setText("");
            }
        runButton.setEnabled(false);
        } else if ("setupTab".equals(tab)) { // Clears the Setup entries.
            gameticksField.setText("");
            endstoneField.setText("");
            width.setText("");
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
    
    private void testClicked(String tab) {
    	
    	if ("crackerTab".equals(tab)) {
    		
    		Random testRandom = new Random();
    		
            for (JTextField field : hopperFields) {
                field.setText(Integer.toString(testRandom.nextInt(16)));
            }
    		
    	} else if ("setupTab".equals(tab)){
    		
            bedrockXField.setText("239");
            bedrockYField.setText("15");
            bedrockZField.setText("-41");
            gameticksField.setText("1562");
            initialTickField.setText("200");
            endstoneField.setText("8");
            
    	}
    	
    }

    private void updateMobSwitches() {
        Settings.mobSwitches = new ArrayList<>();
        for (java.awt.Component comp : mobSwitchPanel.getComponents()) {
            if (comp instanceof JCheckBox checkBox) {
                if (checkBox.isSelected()) {
                    Settings.mobSwitches.add(checkBox.getText());
                }
            }
        }
    }

    private void updatePosFields() {
        if (!playerChunkXField.getText().isEmpty() && !playerChunkYField.getText().isEmpty() && !playerChunkZField.getText().isEmpty()) {
            Settings.playerChunk[0] = Integer.parseInt(playerChunkXField.getText().trim());
            Settings.playerChunk[1] = Integer.parseInt(playerChunkYField.getText().trim());
            Settings.playerChunk[2] = Integer.parseInt(playerChunkZField.getText().trim());
        }

        if (!controlPlayerXField.getText().isEmpty() && !controlPlayerYField.getText().isEmpty() && !controlPlayerZField.getText().isEmpty()) {
            Designs.customControlledPlayerCoords[0] = Integer.parseInt(controlPlayerXField.getText().trim());
            Designs.customControlledPlayerCoords[1] = Integer.parseInt(controlPlayerYField.getText().trim());
            Designs.customControlledPlayerCoords[2] = Integer.parseInt(controlPlayerZField.getText().trim());
        }

        if (!extraPlayerXField.getText().isEmpty() && !extraPlayerYField.getText().isEmpty() && !extraPlayerZField.getText().isEmpty()) {
            Designs.customExtraPlayerCoords[0] = Integer.parseInt(extraPlayerXField.getText().trim());
            Designs.customExtraPlayerCoords[1] = Integer.parseInt(extraPlayerYField.getText().trim());
            Designs.customExtraPlayerCoords[2] = Integer.parseInt(extraPlayerZField.getText().trim());
        }

    }

    public List<String> getDesigns(String version, boolean savestate) {
        List<String> matches = new ArrayList<>();

        for (Map<String, Object> design : Designs.designs) {
            @SuppressWarnings("unchecked") List<String> versions = (List<String>) design.get("versions");
            boolean versionMatches = (versions == null) || versions.contains(version);
            Object savestateObj = design.get("savestate");
            boolean designSavestate = (savestateObj instanceof Boolean) && (Boolean) savestateObj;
            boolean savestateMatches = (savestateObj == null) || (designSavestate == savestate);

            if (versionMatches && savestateMatches) {
                matches.add((String) design.get("name"));
            }

        }

        return matches;
    }
    
    /*
     * Dynamic font size.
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
     * The following methods manage external links.
     * The first one creates blue labels containing the desired display text, associated to a URL.
     * The second method is called whenever the user clicks on the label, it will try opening the URL on the default web browser.
     * The third method will offer alternative ways of accessing the URL if the web browser doesn't open.
     */
    
    private JLabel createLinkLabel(String text, String url) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.CYAN);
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

}
