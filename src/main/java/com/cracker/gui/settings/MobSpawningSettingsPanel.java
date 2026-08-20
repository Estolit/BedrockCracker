package com.cracker.gui.settings;

import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.cracker.App;
import com.cracker.gui.components.IconTitledBorder;
import com.cracker.gui.components.InfoLabel;
import com.cracker.gui.components.NumberField;
import com.cracker.minecraft.ChunkPos;
import com.cracker.minecraft.MobType;
import com.cracker.settings.MobSpawningSettings;
import com.formdev.flatlaf.FlatClientProperties;

@SuppressWarnings("serial")
public class MobSpawningSettingsPanel extends JPanel {
	
	private static final int DYNAMIC_ROWS = 0;
	private static final int GRID_COLUMNS = 1;
	
	private static final int GAP_X = 10;
	private static final int GAP_Y = 10;
	
	private static final int PADDING = 25;
	
	private static final ImageIcon MOB_SPAWNING_ICON = new ImageIcon(MobSpawningSettingsPanel.class.getResource("/images/egg_icon.png"));
	
	private final IconTitledBorder titledBorder = new IconTitledBorder(MOB_SPAWNING_ICON);
	private final InfoLabel mobSwitchesLabel = new InfoLabel();
	private final InfoLabel controlChunkLabel = new InfoLabel();
	
	private final JCheckBox[] mobSwitchChecks = new JCheckBox[] {
    		new JCheckBox(), 
    		new JCheckBox(), 
    		new JCheckBox(), 
    		new JCheckBox()};
	private final JTextField controlChunkXField = new NumberField(4);
	private final JTextField controlChunkZField = new NumberField(4);
	
	public MobSpawningSettingsPanel() {

        setLayout(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        
        setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
    	
        add(new MobSwitchEntryPanel());
        add(new ControlChunkPosEntryPanel());
	}
	
	private class MobSwitchEntryPanel extends JPanel {
		
		private MobSwitchEntryPanel() {
			
			initMobSwitchChecks();
		
	        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

	        add(mobSwitchesLabel);
	        add(Box.createVerticalStrut(5));
	        
	        JPanel switchesPanel = new JPanel();
	        switchesPanel.setLayout(new BoxLayout(switchesPanel, BoxLayout.Y_AXIS));
	        switchesPanel.setAlignmentX(JPanel.CENTER_ALIGNMENT);

	        for (JCheckBox mobSwitchCheck : mobSwitchChecks) {
	            mobSwitchCheck.setSelected(true);
	            switchesPanel.add(mobSwitchCheck);
	        }

	        add(switchesPanel);  
	        
	        add(Box.createVerticalStrut(5)); //maybe move up one level TODO and maybe delete obviously
	        
	        refreshPlaceholders();
		}
		
		private void initMobSwitchChecks() {
			
	        for (JCheckBox mobSwitchCheck : mobSwitchChecks) {
	            
	            mobSwitchCheck.addActionListener(e -> {
	            	refreshPlaceholders();
	            });
	        }
		}
	}
	
	private class ControlChunkPosEntryPanel extends JPanel {
		
		private ControlChunkPosEntryPanel() {
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    	
	        JPanel controlChunkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
	        controlChunkRow.add(controlChunkXField);
	        controlChunkRow.add(controlChunkZField);

	    	add(controlChunkLabel);
	    	add(Box.createVerticalStrut(5));
	        add(controlChunkRow);
		}
	}
	
	public MobSpawningSettings parseSettings() {
		
		boolean mobSpawning = !(
				mobSwitchChecks[0].isSelected() && 
				mobSwitchChecks[1].isSelected() && 
				mobSwitchChecks[2].isSelected() && 
				mobSwitchChecks[3].isSelected());
    			
		Map<MobType,Boolean> switches = Map.of(
				MobType.HOSTILE, mobSwitchChecks[0].isSelected(),
				MobType.PASSIVE, mobSwitchChecks[1].isSelected(),
				MobType.AMBIENT, mobSwitchChecks[2].isSelected(),
				MobType.WATER, mobSwitchChecks[3].isSelected()         
		);
		
		int controlChunkX = !mobSpawning ? 0 : Integer.parseInt(controlChunkXField.getText().trim());
		int controlChunkZ = !mobSpawning ? 0 : Integer.parseInt(controlChunkZField.getText().trim());
		
		ChunkPos controlChunk = new ChunkPos(controlChunkX, controlChunkZ);
    	
    	return new MobSpawningSettings(
    			mobSpawning,
    			switches,
    			controlChunk);
	}
	
	public void loadSettings(MobSpawningSettings mobSpawningSettings) {
		
		mobSwitchChecks[0].setSelected(mobSpawningSettings.switches().get(MobType.HOSTILE));
		mobSwitchChecks[1].setSelected(mobSpawningSettings.switches().get(MobType.PASSIVE));
		mobSwitchChecks[2].setSelected(mobSpawningSettings.switches().get(MobType.AMBIENT));
		mobSwitchChecks[3].setSelected(mobSpawningSettings.switches().get(MobType.WATER));
		
		controlChunkXField.setText(mobSpawningSettings.mobSpawning() ? String.valueOf(mobSpawningSettings.controlChunkPos().getX()) : "");
		controlChunkZField.setText(mobSpawningSettings.mobSpawning() ? String.valueOf(mobSpawningSettings.controlChunkPos().getZ()) : "");
		
		refreshPlaceholders();
	}
	
	public void clearSettings() {
		
	    mobSwitchChecks[0].setSelected(true);
	    mobSwitchChecks[1].setSelected(true);
	    mobSwitchChecks[2].setSelected(true);
	    mobSwitchChecks[3].setSelected(true);

	    controlChunkXField.setText("");
	    controlChunkZField.setText("");
	}
	
	public void refreshPlaceholders() {
    	
        boolean mobSpawning = !(
                mobSwitchChecks[0].isSelected() &&
                mobSwitchChecks[1].isSelected() &&
                mobSwitchChecks[2].isSelected() &&
                mobSwitchChecks[3].isSelected());
        
        controlChunkXField.setEnabled(mobSpawning);
        controlChunkZField.setEnabled(mobSpawning);
        
        controlChunkXField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, !mobSpawning ? "-" : "X");
        controlChunkZField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, !mobSpawning ? "-" : "Z");
	}
	
	public void updateTranslations() {
    	titledBorder.setTitle(App.TRANSLATIONS.get("settings.mobSpawning"));
    	
    	mobSwitchesLabel.setText(App.TRANSLATIONS.get("settings.mobSwitches"));
    	//mobSwitchesLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	mobSwitchesLabel.setToolTipTitle(App.TRANSLATIONS.get("settings.mobSwitches"));
    	mobSwitchesLabel.setToolTipDescription(App.TRANSLATIONS.get("settings.mobSwitches.tooltip"));
    	
    	controlChunkLabel.setText(App.TRANSLATIONS.get("settings.controlChunk"));
    	//controlChunkLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	controlChunkLabel.setToolTipTitle(App.TRANSLATIONS.get("settings.controlChunk"));
    	controlChunkLabel.setToolTipDescription(App.TRANSLATIONS.get("settings.controlChunk.tooltip"));
    	
        mobSwitchChecks[0].setText(App.TRANSLATIONS.get("mob.hostile"));
        mobSwitchChecks[1].setText(App.TRANSLATIONS.get("mob.passive"));
        mobSwitchChecks[2].setText(App.TRANSLATIONS.get("mob.ambient"));
        mobSwitchChecks[3].setText(App.TRANSLATIONS.get("mob.water"));
	}
}
