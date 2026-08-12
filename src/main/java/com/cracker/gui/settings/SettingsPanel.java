package com.cracker.gui.settings;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.cracker.gui.AppWindow;
import com.cracker.gui.components.ConstrainedPanel;
import com.cracker.gui.components.ScrollPane;
import com.cracker.profiles.Profile;
import com.cracker.App;
import com.cracker.settings.Settings;

@SuppressWarnings("serial")
public class SettingsPanel extends JPanel {
	
	private static final ImageIcon TNT_ICON = new ImageIcon(SettingsPanel.class.getResource("/images/tnt.png"));
	private static final ImageIcon TNT_ANIMATION = new ImageIcon(SettingsPanel.class.getResource("/images/tnt.gif"));
	private static final ImageIcon EXPLOSION_ANIMATION = new ImageIcon(SettingsPanel.class.getResource("/images/explosion.gif"));
	private static final ImageIcon LEVER_OFF_ICON = new ImageIcon(SettingsPanel.class.getResource("/images/lever_off.png"));
	private static final ImageIcon LEVER_ON_ICON = new ImageIcon(SettingsPanel.class.getResource("/images/lever_on.png"));
	
	private AppWindow appWindow;

	private JComboBox<String> profileBox;
	
	private JButton runButton;
	private JButton clearButton;
	
	MinecraftSettingsPanel minecraftSettingsPanel;
	PillarSettingsPanel pillarSettingsPanel;
	DesignSettingsPanel designSettingsPanel;
	MobSpawningSettingsPanel mobSpawningSettingsPanel;
	
	private ActionListener profileSelection = e -> profileSelected();
	private final Timer clearAnimationTimer = new Timer(2100, e -> clearButton.setIcon(TNT_ICON));

	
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

    public SettingsPanel(AppWindow appWindow) {
    	
    	this.appWindow = appWindow;
    	this.clearAnimationTimer.setRepeats(false);
    	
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
    	
    	minecraftSettingsPanel = new MinecraftSettingsPanel();
    	pillarSettingsPanel = new PillarSettingsPanel();
    	designSettingsPanel = new DesignSettingsPanel();
    	mobSpawningSettingsPanel = new MobSpawningSettingsPanel();
    	
    	minecraftSettingsPanel.setVersionChangeListener(designSettingsPanel::setVersion);
    	minecraftSettingsPanel.notifyVersionChange();
    	
    	settingsGrid.add(new ConstrainedPanel(minecraftSettingsPanel, MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(new ConstrainedPanel(pillarSettingsPanel, MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(new ConstrainedPanel(designSettingsPanel, MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	settingsGrid.add(new ConstrainedPanel(mobSpawningSettingsPanel, MAX_CELL_WIDTH, MAX_CELL_HEIGHT));
    	
        add(new ScrollPane(new ConstrainedPanel(settingsGrid, GRID_COLUMNS * MAX_CELL_WIDTH, GRID_ROWS * MAX_CELL_HEIGHT)));
        add(new ButtonPanel(), BorderLayout.SOUTH);
        
        //updatePosFields(); TODO
    }
    
	/*
	 * Settings reading.
	 * 
	 * This method reads the values the user has entered and creates a UserSettings record.
	 * We consider -0 values for x and z coordinates for the bedrockPos entry. It's overwritten by -16, a valid integer, as both will behave as any (negative) 16 multiple in the simulation.
	 * numPlayers is defaulted to 1 in case the user doesn't mark the multiplayer check box. (Only one player in singleplayer worlds)
	 * pillarWidth is defaulted to 0 in case the user chooses not to force a particular width for the pillar. 0 is arbitrary and will not have an effect later in the simulation.
	 */
    
    public Settings generateSettings() {
    	
    	return new Settings(
    	    	minecraftSettingsPanel.parseSettings(),
    	    	pillarSettingsPanel.parseSettings(),
    	    	designSettingsPanel.parseSettings(),
    	    	mobSpawningSettingsPanel.parseSettings());
    }
    
    private class ButtonPanel extends JPanel {

        private ButtonPanel() {

          setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

          JPanel bottomPanel = new JPanel(new BorderLayout());

          JPanel buttonPanel = new JPanel();

          runButton = new JButton("Run");
          clearButton = new JButton("Clear");

          runButton.setIcon(LEVER_OFF_ICON);
          runButton.setPressedIcon(LEVER_ON_ICON);

          clearButton.setIcon(TNT_ICON);

          buttonPanel.add(runButton);
          buttonPanel.add(clearButton);

          JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

          profileBox = new JComboBox<>();
          profileBox.setPrototypeDisplayValue("XXXXXXXXXXX");

          for (String profile : App.PROFILES.getProfiles().keySet()) {
            profileBox.addItem(profile);
          }

          profileBox.setSelectedIndex(-1);

          JButton saveButton = new JButton("+");
          JButton deleteButton = new JButton("-");

          profileBox.addActionListener(profileSelection);
          saveButton.addActionListener(e -> saveProfileClicked());
          deleteButton.addActionListener(e -> deleteProfileClicked());

          profilePanel.add(profileBox);
          profilePanel.add(saveButton);
          profilePanel.add(deleteButton);

          bottomPanel.add(buttonPanel, BorderLayout.EAST);
          bottomPanel.add(profilePanel, BorderLayout.WEST);

          clearButton.addActionListener(e -> clearClicked());
          runButton.addActionListener(e -> appWindow.runClicked());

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
		Settings settings = App.PROFILES.getProfile(profileName).settings();
		
		minecraftSettingsPanel.loadSettings(settings.minecraftSettings());
		pillarSettingsPanel.loadSettings(settings.pillarSettings());
		designSettingsPanel.loadSettings(settings.designSettings());
		mobSpawningSettingsPanel.loadSettings(settings.mobSpawningSettings());
		
		//updatePosFields(); TODO
	}
	
	private void saveProfileClicked() {
		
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
        
		Settings settingsData = generateSettings();
		
		if (!App.PROFILES.getProfiles().containsKey(profileName)) {
			
			profileBox.addItem(profileName);
		}
		
		try {
			App.PROFILES.save(new Profile(profileName, settingsData));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		profileBox.setSelectedItem(profileName);
		
		profileBox.addActionListener(profileSelection);
	}
	
	private void deleteProfileClicked() {
		
		profileBox.removeActionListener(profileSelection);
		
        String profileName = (String) profileBox.getSelectedItem();

        if (profileName == null) return;

        int response = JOptionPane.showConfirmDialog(
        		SwingUtilities.getWindowAncestor(this),
                "Delete profile \"" + profileName + "\"?",
                "Confirm Profile Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (response != JOptionPane.YES_OPTION) return;

        try {
			App.PROFILES.delete(profileName);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        profileBox.removeItem(profileName);
        
        profileBox.setSelectedIndex(-1);
        
        profileBox.addActionListener(profileSelection);
	}
    
	  private void clearClicked() {
		  
		    clearAnimationTimer.stop();
		  
		    clearButton.setIcon(TNT_ANIMATION);
		    
		    int response = JOptionPane.showConfirmDialog(
		        SwingUtilities.getWindowAncestor(this),
		        "Are you sure you want to clear all fields in this tab?",
		        "Confirm Clear",
		        JOptionPane.YES_NO_OPTION
		    );

		    if (response != JOptionPane.YES_OPTION) {
		      clearButton.setIcon(TNT_ICON);
		      return;
		    }
		    clearButton.setIcon(EXPLOSION_ANIMATION);
		    
		    minecraftSettingsPanel.clearSettings();
		    pillarSettingsPanel.clearSettings();
		    designSettingsPanel.clearSettings();
		    mobSpawningSettingsPanel.clearSettings();

		    profileBox.removeActionListener(profileSelection);
		    profileBox.setSelectedIndex(-1);
		    profileBox.addActionListener(profileSelection);

		    appWindow.setStatus("Cleared");
		    
		    clearButton.setIcon(EXPLOSION_ANIMATION);
		    clearAnimationTimer.restart();
		  }
	  
	  public void updateTranslations() {
		  minecraftSettingsPanel.updateTranslations();
		  pillarSettingsPanel.updateTranslations();
		  designSettingsPanel.updateTranslations();
		  mobSpawningSettingsPanel.updateTranslations();
		  
	  }
}
