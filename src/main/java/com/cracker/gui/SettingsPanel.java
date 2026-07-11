package com.cracker.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.cracker.design.Design;
import com.cracker.design.Schematic;
import com.cracker.design.SchematicViewer;
import com.cracker.gui.SwingUtil.IconTitledBorder;
import com.cracker.manipulation.Simulation;
import com.cracker.design.Design.ChunkPos;
import com.cracker.design.Design.DesignEntry;
import com.cracker.design.Schematic.SchematicData;
import com.cracker.settings.Settings;
import com.cracker.settings.Settings.UserSettings;
import com.cracker.settings.Settings.Vec3i;

@SuppressWarnings("serial")
public class SettingsPanel extends JPanel {
	
	private AppWindow mainWindow;

	private JComboBox<String> versionBox;
	private JComboBox<String> designBox;
	private JComboBox<String> profileBox;
	
	private JTextField controlChunkXField;
	private JTextField controlChunkZField;
	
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
	
	private ActionListener profileSelection = e -> profileSelected();
	private final Settings settings = new Settings();

	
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
    	settingsGrid.add(SwingUtil.wrapPanel(pillarSettings(), MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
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
        
        IconTitledBorder titledBorder = new IconTitledBorder("Minecraft", new ImageIcon(getClass().getResource("/images/grass_icon.png")));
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
    	
        JLabel versionLabel = new JLabel("Version range");
        versionLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        
        versionPanel.add(versionLabel);
        versionPanel.add(Box.createVerticalStrut(5));
        
        versionBox = new JComboBox<>();
        for (String version : Design.AVAILABLE_VERSION_LIST) {
            versionBox.addItem(version);
        }
        versionBox.setSelectedIndex(0);
        versionBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        versionBox.setMaximumSize(new Dimension(120, 50));
        
        versionPanel.add(versionBox);
        
        panel.add(versionPanel);
        
        versionBox.addActionListener(e -> {
        	
            Object selected = versionBox.getSelectedItem();

            if (selected.equals(Design.VERSION_1_8)) {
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
        
        IconTitledBorder titledBorder = new IconTitledBorder("Mob Spawning", new ImageIcon(getClass().getResource("/images/egg_icon.png")));
        titledBorder.setTitleFont(AppWindow.MINECRAFT_FONT_BOLD.deriveFont(AppWindow.BASE_FONT_SIZE));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
    	
        addMobSwitchPanel(rightPanel);
        
        JPanel playerCoords = new JPanel();
        playerCoords.setLayout(new BoxLayout(playerCoords, BoxLayout.Y_AXIS));
        
        addControlChunk(playerCoords);
        
        rightPanel.add(playerCoords);

    	return rightPanel;
    }
    
    private void addMobSwitchPanel(JPanel panel) {
    	
        JPanel mobSwitchPanel = new JPanel();
        mobSwitchPanel.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        mobSwitchPanel.setLayout(new BoxLayout(mobSwitchPanel, BoxLayout.Y_AXIS));

        JLabel mobSwitchLabel = new JLabel("Mob switches");
        mobSwitchPanel.add(mobSwitchLabel);
        
        mobSwitchPanel.add(Box.createVerticalStrut(5));   
        
        mobSwitches = new JCheckBox[] {
        		new JCheckBox(Simulation.MOB_TYPES[0]), 
        		new JCheckBox(Simulation.MOB_TYPES[1]), 
        		new JCheckBox(Simulation.MOB_TYPES[2]), 
        		new JCheckBox(Simulation.MOB_TYPES[3])};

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
    
    private void addControlChunk(JPanel panel) {
    	
    	JPanel controlChunkPanel = new JPanel();
    	controlChunkPanel.setLayout(new BoxLayout(controlChunkPanel, BoxLayout.Y_AXIS));
    	
        JLabel controlChunkLabel = SwingUtil.centeredLabel("Control chunk"); // TODO
        controlChunkPanel.add(controlChunkLabel);
    	
        JPanel controlChunkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        controlChunkXField = SwingUtil.createNumberField(4);
        controlChunkZField = SwingUtil.createNumberField(4);
        controlChunkRow.add(controlChunkXField);
        controlChunkRow.add(controlChunkZField);

        controlChunkPanel.add(controlChunkRow);
        
        panel.add(controlChunkPanel);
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
        IconTitledBorder titledBorder = new IconTitledBorder("Design", new ImageIcon(getClass().getResource("/images/piston_icon.png")));
        titledBorder.setTitleFont(AppWindow.MINECRAFT_FONT_BOLD.deriveFont(AppWindow.BASE_FONT_SIZE));
        
        southWestPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        
        addDesignEntry(southWestPanel);
        
        addDefaultDelayEntry(southWestPanel);
        
        addInstantLineEntry(southWestPanel);

        //addSchematicEntry(southWestPanel);
        
    	return southWestPanel;
    }
    
    private void addDesignEntry(JPanel panel) {
        
    	JPanel designPanel = new JPanel();
    	designPanel.setLayout(new BoxLayout(designPanel, BoxLayout.Y_AXIS));
    	
    	
        JLabel designLabel = new JLabel("Preset");
        designLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        
        designPanel.add(designLabel);
        designPanel.add(Box.createVerticalStrut(5));
        
        
        designBox = new JComboBox<>();
        designBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        designBox.setMaximumSize(new Dimension(120, 50));
        
        designBox.removeAllItems();
        for (String design : getDesigns(versionBox.getSelectedItem().toString())) {
            designBox.addItem(design);
        }
        designBox.setSelectedIndex(0);
        
        designPanel.add(designBox);
        
        panel.add(designPanel);
        
        designBox.addActionListener(e -> { // Saves the design in settings. Displays the right panel if the selected design is custom.
        	
        	updatePosFields();
            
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

    private JPanel pillarSettings() {
        
    	final int DYNAMIC_ROWS = 0;
    	final int GRID_COLUMNS = 1;
    	
    	final int GAP_X = 10;
    	final int GAP_Y = 10;
    	
    	final int PADDING = 25;
    	
        JPanel southEastPanel = new JPanel(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        IconTitledBorder titledBorder = new IconTitledBorder("End Pillar", new ImageIcon(getClass().getResource("/images/crystal_icon.png")));
        titledBorder.setTitleFont(AppWindow.MINECRAFT_FONT_BOLD.deriveFont(AppWindow.BASE_FONT_SIZE));
        
        southEastPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        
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
    	
        boolean mobSpawning = !(
                mobSwitches[0].isSelected() &&
                mobSwitches[1].isSelected() &&
                mobSwitches[2].isSelected() &&
                mobSwitches[3].isSelected());

        Object design = designBox.getSelectedItem();
        if (design == null) { return; }
        boolean custom = design != null && design.toString().equals(Design.CUSTOM);
        DesignEntry designEntry = Design.DESIGNS.stream()
                .filter(d -> design.toString().equals(d.name()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Design not found: " + design));
        
        //schematicChooseButton.setEnabled(custom && mobSpawning);
        //schematicShowButton.setEnabled(custom && mobSpawning);
        //schematicSelectedLabel.setText(custom && mobSpawning ? "No file selected" : "No file needed");
        
        controlChunkXField.setEnabled(mobSpawning);
        controlChunkZField.setEnabled(mobSpawning);
        
        controlChunkXField.putClientProperty("JTextField.placeholderText", !mobSpawning ? "-" : "X");
        controlChunkZField.putClientProperty("JTextField.placeholderText", !mobSpawning ? "-" : "Z");
        
        String instantLinePH = (custom) ? "" : String.valueOf(designEntry.instantLineCalls());
        instantLineField.putClientProperty("JTextField.placeholderText", instantLinePH);
        
        String defaultDelayPH = (custom) ? "" : String.valueOf(designEntry.defaultDelay());
        gameticksField.putClientProperty("JTextField.placeholderText", defaultDelayPH);
            
    }

    public List<String> getDesigns(String version) {
        List<String> matches = new ArrayList<>();

        for (DesignEntry design : Design.DESIGNS) {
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
        DesignEntry designEntry = Design.DESIGNS.stream()
                .filter(d -> design.equals(d.name()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Design not found: " + design));
        boolean custom = design.equals(Design.CUSTOM);
        
		boolean forceWidth = widthEnabledCheck.isSelected();
		boolean mobSpawning = !(
				mobSwitches[0].isSelected() && 
        		mobSwitches[1].isSelected() && 
        		mobSwitches[2].isSelected() && 
        		mobSwitches[3].isSelected());
    			
		Map<String,Boolean> switches = Map.of(
		    Simulation.MOB_TYPES[0], mobSwitches[0].isSelected(),
		    Simulation.MOB_TYPES[1], mobSwitches[1].isSelected(),
		    Simulation.MOB_TYPES[2], mobSwitches[2].isSelected(),
		    Simulation.MOB_TYPES[3], mobSwitches[3].isSelected()         
		);
		
		int controlChunkX = !mobSpawning ? 0 : Integer.parseInt(controlChunkXField.getText().trim());
		int controlChunkZ = !mobSpawning ? 0 : Integer.parseInt(controlChunkZField.getText().trim());
		ChunkPos controlChunk = new ChunkPos(controlChunkX, controlChunkZ);
    			
		Vec3i bedrockPos = new Vec3i(
				bedrockXField.getText().trim().equals("-0") ? -16 : Integer.parseInt(bedrockXField.getText().trim()),
				Integer.parseInt(bedrockYField.getText().trim()),
				bedrockZField.getText().trim().equals("-0") ? -16 : Integer.parseInt(bedrockZField.getText().trim()));
		
    	int instantLineCalls = instantLineField.getText().equals("") && !custom ? designEntry.instantLineCalls() : Integer.parseInt(instantLineField.getText().trim()); 
		int renderDistance = renderDistanceSlider.getValue();
		int numPlayers = multiplayerCheck.isSelected() ? Integer.parseInt(playerNumberField.getText().trim()) : 1;
		int defaultGameticks = gameticksField.getText().equals("") && !custom ? designEntry.defaultDelay() : Integer.parseInt(gameticksField.getText().trim());
		int endstoneHeight = Integer.parseInt(endstoneField.getText().trim());
		int pillarWidth = widthEnabledCheck.isSelected() ? (Integer) width.getSelectedItem() : 0;
		
		File schematicFile = !custom || !mobSpawning ? null : new File(schematicDialog.getDirectory(), schematicDialog.getFile());
    	
    	return new UserSettings(
    			version,
    			design,
    			forceWidth,
    			mobSpawning,
    			switches,
    			schematicFile,
    			controlChunk,
    			bedrockPos,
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
        	
            JPanel bottomPanel = new JPanel(new BorderLayout());
            
            JPanel buttonPanel = new JPanel();
            	
        	runButton = new JButton("Run");
            clearButton = new JButton("Clear");
            
            runButton.setIcon(new ImageIcon(getClass().getResource("/images/run_icon.png")));
            clearButton.setIcon(new ImageIcon(getClass().getResource("/images/barrier_icon.png")));
            
            buttonPanel.add(runButton);
            buttonPanel.add(clearButton);
            
            JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            
            profileBox = new JComboBox<>();
            profileBox.setPrototypeDisplayValue("XXXXXXXXXXX");
            
            for (String profile : settings.getProfiles().keySet()) {
            	profileBox.addItem(profile);
            }
            
            profileBox.setSelectedIndex(-1);
            
            JButton saveButton = new JButton("+");
            JButton deleteButton = new JButton("-");
            
            profileBox.addActionListener(profileSelection);
            saveButton.addActionListener(e -> saveClicked());
            deleteButton.addActionListener(e -> deleteClicked());
            
            profilePanel.add(profileBox);
            profilePanel.add(saveButton);
            profilePanel.add(deleteButton);
            
            bottomPanel.add(buttonPanel, BorderLayout.EAST);
            bottomPanel.add(profilePanel, BorderLayout.WEST);
            
            clearButton.addActionListener(e -> clearClicked());
            runButton.addActionListener(e -> mainWindow.runClicked());
            
            add(Box.createVerticalStrut(5));
            add(new JSeparator());
            add(Box.createVerticalStrut(10));
            
            add(bottomPanel);
    	}
    }
	
	private void profileSelected() {
		
        int response = JOptionPane.showConfirmDialog(
            	SwingUtilities.getWindowAncestor(this),
                "Loading a profile will replace previously entered values. Proceed?",
                "Confirm Profile Loading",
                JOptionPane.YES_NO_OPTION
            );
            if (response != JOptionPane.YES_OPTION) {
            	profileBox.setSelectedIndex(-1);
                return;
            }
		
		String profileName = (String) profileBox.getSelectedItem();
		UserSettings settingsData = settings.getProfile(profileName);
		
		versionBox.setSelectedItem(settingsData.version());
		multiplayerCheck.setSelected(settingsData.numPlayers() > 1);
		playerNumberField.setText(settingsData.numPlayers() > 1 ? String.valueOf(settingsData.numPlayers()) : "");
		renderDistanceSlider.setValue(settingsData.renderDistance());
		
		gameticksField.setText(String.valueOf(settingsData.defaultGameticks()));
		endstoneField.setText(String.valueOf(settingsData.endstoneHeight()));
		widthEnabledCheck.setSelected(settingsData.forceWidth());
		width.setSelectedItem(settingsData.pillarWidth());
		bedrockXField.setText(String.valueOf(settingsData.bedrockPos().x()));
		bedrockYField.setText(String.valueOf(settingsData.bedrockPos().y()));
		bedrockZField.setText(String.valueOf(settingsData.bedrockPos().z()));
		
		designBox.setSelectedItem(settingsData.design());
		instantLineField.setText(String.valueOf(settingsData.instantLineCalls()));
		
		mobSwitches[0].setSelected(settingsData.switches().get(Simulation.MOB_TYPES[0]));
		mobSwitches[1].setSelected(settingsData.switches().get(Simulation.MOB_TYPES[1]));
		mobSwitches[2].setSelected(settingsData.switches().get(Simulation.MOB_TYPES[2]));
		mobSwitches[3].setSelected(settingsData.switches().get(Simulation.MOB_TYPES[3]));
		
		controlChunkXField.setText(settingsData.mobSpawning() ? String.valueOf(settingsData.controlChunk().getX()) : "");
		controlChunkZField.setText(settingsData.mobSpawning() ? String.valueOf(settingsData.controlChunk().getZ()) : "");
		
		updatePosFields();
	}
	
	private void saveClicked() {
		
		profileBox.removeActionListener(profileSelection);
		
        String profileName = (String) JOptionPane.showInputDialog(
        		SwingUtilities.getWindowAncestor(this),
                "Profile name:",
                "Save Profile",
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                profileBox.getSelectedItem());

        if (profileName == null || profileName.isBlank()) return;
        
		try {
			
			UserSettings settingsData = generateSettings();
			
			if (!settings.getProfiles().containsKey(profileName)) {
				
				profileBox.addItem(profileName);
			}
			
            settings.saveProfile(profileName, settingsData);
            
		} catch (IOException e) {
			
			e.printStackTrace();
		}
		
		profileBox.setSelectedItem(profileName);
		
		profileBox.addActionListener(profileSelection);
	}
	
	private void deleteClicked() {
		
		profileBox.removeActionListener(profileSelection);
		
        String profileName = (String) profileBox.getSelectedItem();

        if (profileName == null) return;

        int response = JOptionPane.showConfirmDialog(
        		SwingUtilities.getWindowAncestor(this),
                "Delete profile \"" + profileName + "\"?",
                "Confirm Profile Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (response != JOptionPane.YES_OPTION) {
            return;
        }

        settings.deleteProfile(profileName);
        profileBox.removeItem(profileName);
        
        profileBox.setSelectedIndex(-1);
        
        profileBox.addActionListener(profileSelection);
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
        
        multiplayerCheck.setSelected(false);
        playerNumberField.setText("");
        renderDistanceSlider.setValue(renderDistanceSlider.getMaximum());

        gameticksField.setText("");
        endstoneField.setText("");
        width.setSelectedIndex(-1);
        bedrockXField.setText("");
        bedrockYField.setText("");
        bedrockZField.setText("");
        
        instantLineField.setText("");
        
        mobSwitches[0].setSelected(true);
        mobSwitches[1].setSelected(true);
        mobSwitches[2].setSelected(true);
        mobSwitches[3].setSelected(true);
        
        controlChunkXField.setText("");
        controlChunkZField.setText("");
        
    	profileBox.removeActionListener(profileSelection);
        profileBox.setSelectedIndex(-1);
        profileBox.addActionListener(profileSelection);
        
        mainWindow.setStatus("Cleared");
    }
}
