package com.cracker.gui.settings;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;

import com.cracker.App;
import com.cracker.gui.components.IconTitledBorder;
import com.cracker.gui.components.InfoLabel;
import com.cracker.gui.components.NumberField;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.settings.MinecraftSettings;

@SuppressWarnings("serial")
public class MinecraftSettingsPanel extends JPanel {
	
	private static final int GRID_ROWS = 0;
	private static final int GRID_COLUMNS = 1;
	
	private static final int GAP_X = 10;
	private static final int GAP_Y = 10;
	
	private static final int PADDING = 25;
	
	private static final ImageIcon MINECRAFT_ICON = new ImageIcon(MinecraftSettingsPanel.class.getResource("/images/grass_icon.png"));
	
	private IconTitledBorder titledBorder = new IconTitledBorder(MINECRAFT_ICON);
	private InfoLabel versionRangeLabel = new InfoLabel();
	private InfoLabel multiplayerLabel = new InfoLabel();
	private String multiplayerPlaceholder;
	private InfoLabel renderDistanceLabel = new InfoLabel();
	
	private JComboBox<MinecraftVersion> versionBox = new JComboBox<MinecraftVersion>();
	private JCheckBox multiplayerCheck = new JCheckBox();
	private JTextField playerNumberField = new NumberField(5);
	private JSlider renderDistanceSlider = new JSlider(1, 16, 16);
	
	private VersionChangeListener listener;
	
	public interface VersionChangeListener { //Relocate? TODO
	    void versionChanged(MinecraftVersion version);
	}
	
	public void setVersionChangeListener(VersionChangeListener listener) {
	    this.listener = listener;
	}

	public void notifyVersionChange() {
		listener.versionChanged((MinecraftVersion) versionBox.getSelectedItem());
	}
	
	public MinecraftSettingsPanel() {
		
		updateTranslations();
		
		setLayout(new GridLayout(GRID_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        
        setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));

        add(new VersionEntryPanel());
        add(new MultiplayerEntryPanel());
        add(new RenderDistanceEntryPanel());	
	}
	
	private class VersionEntryPanel extends JPanel {
		
		private VersionEntryPanel() {
			
			initVersionBox();
	    	
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	        
	        add(versionRangeLabel);
	        add(Box.createVerticalStrut(5));
	        add(versionBox);
		}
		
		private void initVersionBox() {
	        
	        for (MinecraftVersion version : Minecraft.AVAILABLE_VERSION_LIST) {
	            versionBox.addItem(version);
	        }
	        
	        versionBox.setSelectedIndex(0);
	        versionBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
	        versionBox.setMaximumSize(new Dimension(120, 50));
	        
	        versionBox.addActionListener(e -> {
	        	
	        	notifyVersionChange();

	            if (versionBox.getSelectedItem() == MinecraftVersion.V1_8) {
	            	
	                renderDistanceSlider.setMaximum(32);
	                
	            } else {
	            	
	                renderDistanceSlider.setMaximum(16);
	                if (renderDistanceSlider.getValue() > 16) renderDistanceSlider.setValue(16);
	            }  
	            
	            // (Removed) Code down here was meant to disable other tabs until the version had been selected. Maybe we should reconsider adding this when we work out a different method of reversing the seed pre1.5
	            
	            // Probably have the Reversal tab change instead, and maybe animate an icon transition.
	        });
		}
	}
	
	private class MultiplayerEntryPanel extends JPanel {
		
		private MultiplayerEntryPanel() {
			
			initMultiplayerCheck();
			initPlayerNumberField();
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    	
	    	add(Box.createVerticalStrut(10)); //Move up one level
	    	
	    	JPanel multiplayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
	    	multiplayerRow.add(multiplayerCheck);
	        multiplayerRow.add(playerNumberField);
	        
	    	add(multiplayerLabel);
	    	add(Box.createVerticalStrut(5));
	        add(multiplayerRow);
	    }
		
		private void initMultiplayerCheck() {
			
	        multiplayerCheck = new JCheckBox();
	        multiplayerCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
			
	        multiplayerCheck.addActionListener(e -> {
	        	
	        	playerNumberField.setEnabled(multiplayerCheck.isSelected());
	        });
		}
		
		private void initPlayerNumberField() {
			
	        playerNumberField.putClientProperty("JTextField.placeholderText", multiplayerPlaceholder);

	        playerNumberField.setEnabled(false);
		}
	}
	
	private class RenderDistanceEntryPanel extends JPanel {
		
		private RenderDistanceEntryPanel() {
			
			initRenderDistanceSlider();
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    	
	        add(renderDistanceLabel);
	        add(Box.createVerticalStrut(5));
	        add(renderDistanceSlider);
		}
		
		private void initRenderDistanceSlider() {
			
	        renderDistanceSlider.setMinorTickSpacing(1);
	        renderDistanceSlider.setPaintTicks(true);
	        renderDistanceSlider.setPaintLabels(true);
	        renderDistanceSlider.setAlignmentX(JSlider.CENTER_ALIGNMENT);
	        renderDistanceSlider.setMaximumSize(new Dimension(200, 60));
	        
	        renderDistanceSlider.addChangeListener(e -> {
	        	
	        	renderDistanceLabel.setText(App.TRANSLATIONS.get("settings.renderDistance", renderDistanceSlider.getValue()));
	        });
		}
	}
	
	public MinecraftSettings parseSettings() {
		
		MinecraftVersion version = (MinecraftVersion) versionBox.getSelectedItem();
		
		int playerNumber = multiplayerCheck.isSelected() ? Integer.parseInt(playerNumberField.getText().trim()) : 1;
		
		int renderDistance = renderDistanceSlider.getValue();
    	
    	return new MinecraftSettings(
    			version,
    			playerNumber,
    			renderDistance);
	}
	
	public void loadSettings(MinecraftSettings minecraftSettings) {
		
		versionBox.setSelectedItem(minecraftSettings.version());
		multiplayerCheck.setSelected(minecraftSettings.playerNumber() > 1);
		playerNumberField.setText(minecraftSettings.playerNumber() > 1 ? String.valueOf(minecraftSettings.playerNumber()) : "");
		renderDistanceSlider.setValue(minecraftSettings.renderDistance());
	}
	
	public void clearSettings() {
		
	    multiplayerCheck.setSelected(false);
	    playerNumberField.setText("");
	    renderDistanceSlider.setValue(renderDistanceSlider.getMaximum());
	}
	
    public void updateTranslations() {
    	titledBorder.setTitle(App.TRANSLATIONS.get("settings.minecraft"));
    	
    	versionRangeLabel.setText(App.TRANSLATIONS.get("settings.versionRange"));
    	//versionRangeLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	versionRangeLabel.setToolTipTitle(App.TRANSLATIONS.get("settings.versionRange"));
    	versionRangeLabel.setToolTipDescription(App.TRANSLATIONS.get("settings.versionRange.tooltip"));
    	
    	multiplayerLabel.setText(App.TRANSLATIONS.get("settings.multiplayer"));
    	//multiplayerLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	multiplayerLabel.setToolTipTitle(App.TRANSLATIONS.get("settings.multiplayer"));
    	multiplayerLabel.setToolTipDescription(App.TRANSLATIONS.get("settings.multiplayer.tooltip"));
    	multiplayerPlaceholder = App.TRANSLATIONS.get("settings.multiplayer.placeholder");
    	
    	renderDistanceLabel.setText(App.TRANSLATIONS.get("settings.renderDistance", renderDistanceSlider.getValue()));
    	//renderDistanceLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	renderDistanceLabel.setToolTipTitle(App.TRANSLATIONS.get("settings.renderDistance"));
    	renderDistanceLabel.setToolTipDescription(App.TRANSLATIONS.get("settings.renderDistance.tooltip"));
    }
}
