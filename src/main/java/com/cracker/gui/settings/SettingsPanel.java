package com.cracker.gui.settings;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.cracker.exception.AppException;
import com.cracker.exception.ExceptionHandler;
import com.cracker.gui.components.BottomBar;
import com.cracker.gui.components.ScrollPane;
import com.cracker.gui.dialog.InfoDialog;
import com.cracker.gui.dialog.ProfileCreationDialog;
import com.cracker.profiles.Profile;
import com.cracker.profiles.ProfileStorage;
import com.cracker.settings.Settings;
import com.cracker.translation.DialogKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;

@SuppressWarnings("serial")
public class SettingsPanel extends JPanel {
	
	private static final int GRID_ROWS = 2;
	private static final int GRID_COLUMNS = 2;
	
	private static final int GAP_X = 10;
	private static final int GAP_Y = 10;
	
	private static final int PADDING = 10;
	
	private final MinecraftSettingsPanel minecraftSettingsPanel = new MinecraftSettingsPanel();
	private final PillarSettingsPanel pillarSettingsPanel = new PillarSettingsPanel();
	private final DesignSettingsPanel designSettingsPanel = new DesignSettingsPanel();
	private final MobSpawningSettingsPanel mobSpawningSettingsPanel = new MobSpawningSettingsPanel();
	
	private final BottomBar bottomBar = new BottomBar();
	
	private final JComboBox<String> profileBox= new JComboBox<>();
	
	private final ActionListener profileSelection = e -> profileSelected();

	public void setRunListener(Runnable listener) {
	    bottomBar.setRunListener(listener);
	}
	
    public void setStatusListener(Consumer<String> listener) {
	  	bottomBar.setStatusListener(listener);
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

    public SettingsPanel() {
    	
    	minecraftSettingsPanel.setVersionListener(designSettingsPanel::setVersion);
    	minecraftSettingsPanel.notifyVersionChange();
    	bottomBar.setClearListener(this::clear);
    	bottomBar.setLeftComponent(new ProfilePanel());
    	
    	setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        
    	JPanel settingsGrid = new JPanel(new GridLayout(GRID_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
    	
    	settingsGrid.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    	
    	settingsGrid.add(minecraftSettingsPanel);
    	settingsGrid.add(pillarSettingsPanel);
    	settingsGrid.add(designSettingsPanel);
    	settingsGrid.add(mobSpawningSettingsPanel);
    	
        add(new ScrollPane(settingsGrid));
        add(bottomBar, BorderLayout.SOUTH);
    }
    
	/*
	 * Settings reading.
	 * 
	 * This method reads the values the user has entered and creates a UserSettings record.
	 * We consider -0 values for x and z coordinates for the bedrockPos entry. It's overwritten by -16, a valid integer, as both will behave as any (negative) 16 multiple in the simulation.
	 * numPlayers is defaulted to 1 in case the user doesn't mark the multiplayer check box. (Only one player in singleplayer worlds)
	 * pillarWidth is defaulted to 0 in case the user chooses not to force a particular width for the pillar. 0 is arbitrary and will not have an effect later in the simulation.
	 */
    
    public Settings generateSettings() throws AppException {
    	
    	return new Settings(
    	    	minecraftSettingsPanel.parseSettings(),
    	    	pillarSettingsPanel.parseSettings(),
    	    	designSettingsPanel.parseSettings(),
    	    	mobSpawningSettingsPanel.parseSettings());
    }
    
    private class ProfilePanel extends JPanel {
    	
    	private ProfilePanel() {
    		
    		setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));

            profileBox.setPrototypeDisplayValue("XXXXXXXXXXX");

            for (String profile : ProfileStorage.INSTANCE.getProfiles().keySet()) {
              profileBox.addItem(profile);
            }

            profileBox.setSelectedIndex(-1);

            JButton saveButton = new JButton("+");
            JButton deleteButton = new JButton("-");

            profileBox.addActionListener(profileSelection);
            saveButton.addActionListener(e -> saveProfileClicked());
            deleteButton.addActionListener(e -> deleteProfileClicked());

            add(profileBox);
            add(saveButton);
            add(deleteButton);
    	}
    }
	
	private void profileSelected() {
		try {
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
			Settings settings = ProfileStorage.INSTANCE.getProfile(profileName).settings();
			
			minecraftSettingsPanel.loadSettings(settings.minecraftSettings());
			pillarSettingsPanel.loadSettings(settings.pillarSettings());
			designSettingsPanel.loadSettings(settings.designSettings());
			mobSpawningSettingsPanel.loadSettings(settings.mobSpawningSettings());
		
		} catch (AppException e) {
			ExceptionHandler.handle(e);
		}
	}
	
	private void saveProfileClicked() {
		try {
			profileBox.removeActionListener(profileSelection);
			
	        String profileName = ProfileCreationDialog.display();
	
	        if (profileName == null || profileName.isBlank()) return;
	        
			Settings settingsData = generateSettings();
			
			if (!ProfileStorage.INSTANCE.getProfiles().containsKey(profileName)) {
				
				profileBox.addItem(profileName);
			}
			
			ProfileStorage.INSTANCE.save(new Profile(profileName, settingsData));
			
			profileBox.setSelectedItem(profileName);
			
			profileBox.addActionListener(profileSelection);
			
		} catch (AppException e){
			ExceptionHandler.handle(e);
		}
	}
	
	private void deleteProfileClicked() {
		try {
			profileBox.removeActionListener(profileSelection);
			
	        String profileName = (String) profileBox.getSelectedItem();
	
	        if (profileName == null) return;
	
	        boolean confirmation = InfoDialog.display(
	        		Translations.INSTANCE.get(OperationKey.DELETE_PROFILE),
	        		Translations.INSTANCE.get(DialogKey.CONFIRMATION_DELETE_PROFILE),
	        		Translations.INSTANCE.get(DialogKey.PROFILE_WILL_BE_DELETED, profileName),
	        		InfoDialog.Type.CONFIRMATION
	        );
	
	        if (!confirmation) return;
	
			ProfileStorage.INSTANCE.delete(profileName);
				
	        profileBox.removeItem(profileName);
	        
	        profileBox.setSelectedIndex(-1);
	        
	        profileBox.addActionListener(profileSelection);
	        
		} catch (AppException e) {
			ExceptionHandler.handle(e);
		}
	}
    
	private void clear() {
		
	    minecraftSettingsPanel.clearSettings();
	    pillarSettingsPanel.clearSettings();
	    designSettingsPanel.clearSettings();
	    mobSpawningSettingsPanel.clearSettings();
	    
	    profileBox.removeActionListener(profileSelection);
	    profileBox.setSelectedIndex(-1);
	    profileBox.addActionListener(profileSelection);
	}
	  
	public void updateTranslations() {
		minecraftSettingsPanel.updateTranslations();
		pillarSettingsPanel.updateTranslations();
		designSettingsPanel.updateTranslations();
		mobSpawningSettingsPanel.updateTranslations();
		
		bottomBar.updateTranslations();
	}
}
