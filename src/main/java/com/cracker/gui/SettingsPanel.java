package com.cracker.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.cracker.design.Design;
import com.cracker.design.Schematic;
import com.cracker.design.SchematicViewer;
import com.cracker.design.Design.DesignEntry;
import com.cracker.design.Schematic.SchematicData;
import com.cracker.settings.Settings.UserSettings;
import com.cracker.settings.Settings.Vec3i;

@SuppressWarnings("serial")
public class SettingsPanel extends JPanel {
	
	private AppWindow mainWindow;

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
	
	private JTextField instantLineField;

	private JSlider renderDistanceSlider;

	private FileDialog schematicDialog;

	private JCheckBox widthEnabledCheck;
	private JCheckBox multiplayerCheck;

	// Setup settings

	private JTextField gameticksField;

	private JTextField endstoneField;
	private JComboBox<Integer> width;

	private JTextField bedrockXField;
	private JTextField bedrockYField;
	private JTextField bedrockZField;
	
	private JButton runButton;
	private JButton clearButton;
	private JButton testButton;
	
	public void setDevMode(boolean enabled) { testButton.setVisible(enabled); }

	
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

    public SettingsPanel(AppWindow mw) {
    	
    	mainWindow = mw;
    	
    	final int GRID_ROWS = 2;
    	final int GRID_COLUMNS = 2;
    	
    	final int GAP_X = 10;
    	final int GAP_Y = 10;
    	
    	final int MAX_CELL_WIDTH = 420;
    	final int MAX_CELL_HEIGHT = 450;
    	
    	final int PADDING = 10;
    	
    	setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        
    	JPanel settingsGrid = new JPanel(new GridLayout(GRID_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
    	
    	settingsGrid.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    	
    	settingsGrid.add(SwingUtil.wrapPanel(minecraftSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(SwingUtil.wrapPanel(setupSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(SwingUtil.wrapPanel(designSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(SwingUtil.wrapPanel(mobSpawningSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	
        add(SwingUtil.getScrollPane(SwingUtil.wrapPanel(settingsGrid, GRID_COLUMNS * MAX_CELL_WIDTH, GRID_ROWS * MAX_CELL_HEIGHT)));
        add(new ButtonPanel(), BorderLayout.SOUTH);
        
        updatePosFields();
    }
    
    private JPanel minecraftSettings() {
    	
    	final int GRID_ROWS = 0;
    	final int GRID_COLUMNS = 1;
    	
    	final int GAP_X = 10;
    	final int GAP_Y = 10;
    	
    	final int PADDING = 25;
    	
        JPanel northWestPanel = new JPanel(new GridLayout(GRID_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        
        TitledBorder titledBorder = new TitledBorder("Minecraft");
        titledBorder.setTitleFont(AppWindow.MINECRAFT_FONT_BOLD.deriveFont(AppWindow.BASE_FONT_SIZE));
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
        
        versionBox.addActionListener(e -> {
        	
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
    	
    	JLabel multiplayerLabel = SwingUtil.centeredLabel("Multiplayer");
    	multiplayerPanel.add(multiplayerLabel);
    	
    	multiplayerPanel.add(Box.createVerticalStrut(5));
    	
    	JPanel multiplayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
    	
        multiplayerCheck = new JCheckBox();
        multiplayerCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
        multiplayerRow.add(multiplayerCheck);
        
        playerNumberField = SwingUtil.createNumberField(5);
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
        	   
        	    String dynamicPlurality =
        	    		(playerNumberField.getText().trim().isEmpty() || !(Integer.parseInt(playerNumberField.getText().trim()) > 2))
        	                    ? "Extra player coordinates"
        	                    : "Extra players coordinates";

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
    	
    	final int PADDING = 25;

        JPanel rightPanel = new JPanel(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        
        TitledBorder titledBorder = new TitledBorder("Mob Spawning");
        titledBorder.setTitleFont(AppWindow.MINECRAFT_FONT_BOLD.deriveFont(AppWindow.BASE_FONT_SIZE));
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
    	
        JLabel controlPlayerLabel = SwingUtil.centeredLabel("Player coordinates"); // TODO
        controlPlayerPanel.add(controlPlayerLabel);
    	
        JPanel controlPlayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        controlPlayerXField = SwingUtil.createNumberField(4);
        controlPlayerYField = SwingUtil.createNumberField(4);
        controlPlayerZField = SwingUtil.createNumberField(4);
        controlPlayerRow.add(controlPlayerXField);
        controlPlayerRow.add(controlPlayerYField);
        controlPlayerRow.add(controlPlayerZField);

        controlPlayerPanel.add(controlPlayerRow);
        
        panel.add(controlPlayerPanel);
    }
    
    private void addExtraPlayer(JPanel panel) {
    	
    	JPanel extraPlayerPanel = new JPanel();
    	extraPlayerPanel.setLayout(new BoxLayout(extraPlayerPanel, BoxLayout.Y_AXIS));
    	
    	extraPlayerLabel = SwingUtil.centeredLabel("Extra player coordinates");
        extraPlayerPanel.add(extraPlayerLabel);
        
        JPanel extraPlayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        extraPlayerXField = SwingUtil.createNumberField(4);
        extraPlayerYField = SwingUtil.createNumberField(4);
        extraPlayerZField = SwingUtil.createNumberField(4);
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
    	
    	final int PADDING = 25;
    	
        JPanel southWestPanel = new JPanel(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        TitledBorder titledBorder = new TitledBorder("Design");
        titledBorder.setTitleFont(AppWindow.MINECRAFT_FONT_BOLD.deriveFont(AppWindow.BASE_FONT_SIZE));
        
        southWestPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        
        addDesignEntry(southWestPanel);
        
        addInstantLineEntry(southWestPanel);

        addSchematicEntry(southWestPanel);
        
    	return southWestPanel;
    }
    
    private void addDesignEntry(JPanel panel) {
        
    	JPanel designPanel = new JPanel();
    	designPanel.setLayout(new BoxLayout(designPanel, BoxLayout.Y_AXIS));
    	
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
            
            Object design = designBox.getSelectedItem();
            boolean custom = design != null && design.toString().equals(Design.CUSTOM);
            
            instantLineField.setEnabled(custom);
            schematicChooseButton.setEnabled(custom);
            schematicShowButton.setEnabled(custom);
            schematicSelectedLabel.setText(custom ? "No file selected" : "No file needed");
            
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
    
    private void addInstantLineEntry(JPanel panel) {
    	
    	JPanel instantLinePanel = new JPanel();
    	instantLinePanel.setLayout(new BoxLayout(instantLinePanel, BoxLayout.Y_AXIS));
    	
    	instantLinePanel.add(SwingUtil.centeredLabel("Instant line calls"));
    	instantLinePanel.add(Box.createVerticalStrut(3));
        instantLineField = SwingUtil.createNumberField(5);
        instantLineField.setMaximumSize(new Dimension(120, 45));
        instantLineField.setEnabled(false);
        instantLinePanel.add(instantLineField);
        
        panel.add(instantLinePanel);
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
        schematicFilePanel.add(Box.createVerticalStrut(5));
        schematicFilePanel.add(schematicShowButton);
        
        panel.add(schematicFilePanel);

        schematicChooseButton.addActionListener(e -> {
        	
            schematicDialog = new FileDialog(schematicDialog, "Select .schematic file", FileDialog.LOAD);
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
                		SwingUtilities.getWindowAncestor(this),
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
                		SwingUtilities.getWindowAncestor(this),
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
    	
    	final int PADDING = 25;
    	
        JPanel southEastPanel = new JPanel(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        TitledBorder titledBorder = new TitledBorder("Setup");
        titledBorder.setTitleFont(AppWindow.MINECRAFT_FONT_BOLD.deriveFont(AppWindow.BASE_FONT_SIZE));
        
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
    	
    	defaultDelayPanel.add(SwingUtil.centeredLabel("Default delay"));
    	defaultDelayPanel.add(Box.createVerticalStrut(3));
        gameticksField = SwingUtil.createNumberField(5);
        gameticksField.setMaximumSize(new Dimension(120, 45));
        defaultDelayPanel.add(gameticksField);
        defaultDelayPanel.add(Box.createVerticalStrut(3));
        
        panel.add(defaultDelayPanel);
    }
    
    private void addEndstoneEntry(JPanel panel) {
    	
    	JPanel endstonePanel = new JPanel();
    	endstonePanel.setLayout(new BoxLayout(endstonePanel, BoxLayout.Y_AXIS));
    	
        JLabel endstoneLabel = SwingUtil.centeredLabel("Endstone height");
        endstonePanel.add(endstoneLabel);
        endstonePanel.add(Box.createVerticalStrut(3));
        endstoneField = SwingUtil.createNumberField(5);
        endstoneField.setMaximumSize(new Dimension(120, 45));
        endstonePanel.add(endstoneField);
        endstonePanel.add(Box.createVerticalStrut(5));
        
        panel.add(endstonePanel);
    }
    
    private void addWidthEntry(JPanel panel) {
    	
    	JPanel widthPanel = new JPanel();
    	widthPanel.setLayout(new BoxLayout(widthPanel, BoxLayout.Y_AXIS));
    	
        JLabel widthLabel = SwingUtil.centeredLabel("Pillar width");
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
    	
    	bedrockPanel.add(SwingUtil.centeredLabel("Bedrock position"));
    	bedrockPanel.add(Box.createVerticalStrut(5));
        JPanel bedrockRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        bedrockXField = SwingUtil.createNumberField(4);
        bedrockYField = SwingUtil.createNumberField(4);
        bedrockZField = SwingUtil.createNumberField(4);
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
    
    private void updatePosFields() {

        boolean multiplayer = multiplayerCheck.isSelected();

        boolean allMobswitches =
                mobSwitches[0].isSelected() &&
                mobSwitches[1].isSelected() &&
                mobSwitches[2].isSelected() &&
                mobSwitches[3].isSelected();

        Object design = designBox.getSelectedItem();
        if (design == null) { return; }
        boolean custom = design != null && design.toString().equals(Design.CUSTOM);
        DesignEntry designEntry = Design.designs.stream()
                .filter(d -> design.toString().equals(d.name()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Design not found: " + design));

        controlPlayerXField.setEnabled(custom && !allMobswitches);
        controlPlayerYField.setEnabled(custom && !allMobswitches);
        controlPlayerZField.setEnabled(custom && !allMobswitches);

        extraPlayerXField.setEnabled(custom && !allMobswitches && multiplayer);
        extraPlayerYField.setEnabled(custom && !allMobswitches && multiplayer);
        extraPlayerZField.setEnabled(custom && !allMobswitches && multiplayer);
        
        String controlPlayerXPH = (allMobswitches) ? "-" : ((custom) ? "X" : String.valueOf(designEntry.controlPlayerPos().x()));
        String controlPlayerYPH = (allMobswitches) ? "-" : ((custom) ? "Y" : String.valueOf(designEntry.controlPlayerPos().y()));
        String controlPlayerZPH = (allMobswitches) ? "-" : ((custom) ? "Z" : String.valueOf(designEntry.controlPlayerPos().z()));
        
        String extraPlayerXPH = (allMobswitches || !multiplayer) ? "-" : ((custom) ? "X" : String.valueOf(designEntry.extraPlayerPos().x()));
        String extraPlayerYPH = (allMobswitches || !multiplayer) ? "-" : ((custom) ? "Y" : String.valueOf(designEntry.extraPlayerPos().y()));
        String extraPlayerZPH = (allMobswitches || !multiplayer) ? "-" : ((custom) ? "Z" : String.valueOf(designEntry.extraPlayerPos().z()));
        
        controlPlayerXField.putClientProperty("JTextField.placeholderText", controlPlayerXPH);
        controlPlayerYField.putClientProperty("JTextField.placeholderText", controlPlayerYPH);
        controlPlayerZField.putClientProperty("JTextField.placeholderText", controlPlayerZPH);
        
        extraPlayerXField.putClientProperty("JTextField.placeholderText", extraPlayerXPH);
        extraPlayerYField.putClientProperty("JTextField.placeholderText", extraPlayerYPH);
        extraPlayerZField.putClientProperty("JTextField.placeholderText", extraPlayerZPH);
            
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
	 * Settings reading.
	 * 
	 * This method reads the values the user has entered and creates a UserSettings record.
	 * We consider -0 values for x and z coordinates for the bedrockPos entry. It's overwritten by -16, a valid integer, as both will behave as any (negative) 16 multiple in the simulation.
	 * numPlayers is defaulted to 1 in case the user doesn't mark the multiplayer check box. (Only one player in singleplayer worlds)
	 * pillarWidth is defaulted to 0 in case the user chooses not to force a particular width for the pillar. 0 is arbitrary and will not have an effect later in the simulation.
	 */
    
    public UserSettings generateSettings() throws IOException {
    			
		String version = versionBox.getSelectedItem().toString();
		String design = designBox.getSelectedItem().toString();
        DesignEntry designEntry = Design.designs.stream()
                .filter(d -> design.equals(d.name()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Design not found: " + design));
    			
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
		
		Vec3i controlPlayerPos = !design.equals(Design.CUSTOM) || !mobSpawning ? designEntry.controlPlayerPos() : new Vec3i(
	            Integer.parseInt(controlPlayerXField.getText().trim()),
	            Integer.parseInt(controlPlayerYField.getText().trim()),
	            Integer.parseInt(controlPlayerZField.getText().trim()));
		
		Vec3i extraPlayerPos = !design.equals(Design.CUSTOM) || !mobSpawning || !multiplayer ? designEntry.extraPlayerPos() : new Vec3i(
            Integer.parseInt(extraPlayerXField.getText().trim()),
            Integer.parseInt(extraPlayerYField.getText().trim()),
            Integer.parseInt(extraPlayerZField.getText().trim()));
		
    	int instantLineCalls = (!design.equals(Design.CUSTOM)) ? designEntry.instantLineCalls() : Integer.parseInt(instantLineField.getText().trim()); 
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
    			instantLineCalls,
    			renderDistance,
    			numPlayers,
    			defaultGameticks,
    			endstoneHeight,
    			pillarWidth);
    }
    
	private class ButtonPanel extends JPanel {
    	
    	private ButtonPanel() {

            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        	
            JPanel buttonRow = new JPanel();
            	
        	runButton = new JButton("Run");
            clearButton = new JButton("Clear");
            testButton = new JButton("Test");
            
            testButton.setVisible(false);
            
            buttonRow.add(runButton);
            buttonRow.add(clearButton);
            buttonRow.add(testButton);
            
            clearButton.addActionListener(e -> clearClicked());
            testButton.addActionListener(e -> testClicked());
            runButton.addActionListener(e -> mainWindow.runClicked());
            
            add(Box.createVerticalStrut(5));
            add(new JSeparator());
            add(Box.createVerticalStrut(10));
            add(buttonRow);  
    	}
    }
    
    private void clearClicked() {
        
        int response = JOptionPane.showConfirmDialog(
        	SwingUtilities.getWindowAncestor(this),
            "Are you sure you want to clear all fields in this tab?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION
        );
        if (response != JOptionPane.YES_OPTION) {
            return;
        }

        gameticksField.setText("");
        endstoneField.setText("");
        width.setSelectedIndex(-1);
        bedrockXField.setText("");
        bedrockYField.setText("");
        bedrockZField.setText("");
        
        mainWindow.setStatus("Cleared");
    }
    
    private void testClicked() {
    		
        bedrockXField.setText("239");
        bedrockYField.setText("15");
        bedrockZField.setText("-41");
        gameticksField.setText("1563");
        endstoneField.setText("8");
        
        versionBox.setSelectedIndex(2);
        designBox.setSelectedIndex(1);
    }
}
