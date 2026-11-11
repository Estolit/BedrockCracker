package com.cracker.gui.settings;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;

import com.cracker.exception.AppException;
import com.cracker.gui.components.IconTitledBorder;
import com.cracker.gui.components.InfoLabel;
import com.cracker.gui.components.NumberField;
import com.cracker.gui.reversal.ReversalPanel;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.settings.MinecraftSettings;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.MessageKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;
import com.formdev.flatlaf.FlatClientProperties;

@SuppressWarnings("serial")
public class MinecraftSettingsPanel extends JPanel {
	
	private static final int GRID_ROWS = 0;
	private static final int GRID_COLUMNS = 1;
	
	private static final int GAP_X = 10;
	private static final int GAP_Y = 10;
	
	private static final int PADDING = 25;
	
	private static final ImageIcon MINECRAFT_ICON = new ImageIcon(MinecraftSettingsPanel.class.getResource("/images/grass_icon.png"));
	
	private final IconTitledBorder titledBorder = new IconTitledBorder(MINECRAFT_ICON);
	private final InfoLabel versionRangeLabel = new InfoLabel();
	private final InfoLabel multiplayerLabel = new InfoLabel();
	private final InfoLabel renderDistanceLabel = new InfoLabel();
	
	private final JComboBox<MinecraftVersion> versionBox = new JComboBox<MinecraftVersion>();
	private final JCheckBox multiplayerCheck = new JCheckBox();
	private final JTextField playerNumberField = new NumberField(5);
	private final JSlider renderDistanceSlider = new JSlider(1, 16, 16);
	
	private Consumer<MinecraftVersion> versionListener;
	
	public void setVersionListener(Consumer<MinecraftVersion>  listener) {
	    versionListener = listener;
	}
	
	public void notifyVersionChange() {
		versionListener.accept((MinecraftVersion) versionBox.getSelectedItem());
		ReversalPanel.setVersion((MinecraftVersion) versionBox.getSelectedItem());
	}
	
	public MinecraftSettingsPanel() {
		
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
	        versionBox.setMaximumSize(new Dimension(140, 50));
	        
	        versionBox.addActionListener(e -> {
	        	
	        	notifyVersionChange();

	            if (((MinecraftVersion) versionBox.getSelectedItem()).hasIncreasedRenderDistance()) {
	                renderDistanceSlider.setMaximum(32);
	                
	            } else {	            	
	                renderDistanceSlider.setMaximum(16);
	                if (renderDistanceSlider.getValue() > 16) renderDistanceSlider.setValue(16);
	            }
	            
	            renderDistanceSlider.setEnabled(((MinecraftVersion) versionBox.getSelectedItem()).hasDynamicTickingRange());
	            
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
			
	        multiplayerCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
			
	        multiplayerCheck.addActionListener(e -> {
	        	
	        	playerNumberField.setEnabled(multiplayerCheck.isSelected());
	        });
		}
		
		private void initPlayerNumberField() {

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
	        
	        renderDistanceSlider.setEnabled(((MinecraftVersion) versionBox.getSelectedItem()).hasDynamicTickingRange());
	        
	        renderDistanceSlider.addChangeListener(e -> {
	        	
	        	renderDistanceLabel.setText(Translations.INSTANCE.get(MessageKey.RENDER_DISTANCE, renderDistanceSlider.getValue()));
	        });
		}
	}
	
	public MinecraftSettings parseSettings() throws AppException {
		try {
			MinecraftVersion version = (MinecraftVersion) versionBox.getSelectedItem();

			int playerNumber = multiplayerCheck.isSelected() ? Integer.parseInt(playerNumberField.getText().trim()) : 1;
			
			int renderDistance = renderDistanceSlider.getValue();
			
			return new MinecraftSettings(
					version,
					playerNumber,
					renderDistance);
			
	    } catch (NumberFormatException e) {
	    	throw new AppException(
	    			OperationKey.PARSE_GUI,
	    			ErrorKey.INVALID_NUMBER_FORMAT,
	    			e
	    		);
	    }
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
    	titledBorder.setTitle(Translations.INSTANCE.get(MessageKey.MINECRAFT));
    	
    	versionRangeLabel.setText(Translations.INSTANCE.get(MessageKey.VERSION_RANGE));
    	//versionRangeLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	versionRangeLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.VERSION_RANGE));
    	versionRangeLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.VERSION_RANGE.tooltipKey()));
    	
    	multiplayerLabel.setText(Translations.INSTANCE.get(MessageKey.MULTIPLAYER));
    	//multiplayerLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	multiplayerLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.MULTIPLAYER));
    	multiplayerLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.MULTIPLAYER.tooltipKey()));
        playerNumberField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, Translations.INSTANCE.get(MessageKey.MULTIPLAYER_PLACEHOLDER));
    	
    	renderDistanceLabel.setText(Translations.INSTANCE.get(MessageKey.RENDER_DISTANCE, renderDistanceSlider.getValue()));
    	//renderDistanceLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	renderDistanceLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.RENDER_DISTANCE));
    	renderDistanceLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.RENDER_DISTANCE.tooltipKey()));
    }
}
