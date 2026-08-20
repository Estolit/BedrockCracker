package com.cracker.gui.settings;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.cracker.App;
import com.cracker.design.Design;
import com.cracker.gui.components.IconTitledBorder;
import com.cracker.gui.components.InfoLabel;
import com.cracker.gui.components.NumberField;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.settings.DesignSettings;
import com.formdev.flatlaf.FlatClientProperties;

@SuppressWarnings("serial")
public class DesignSettingsPanel extends JPanel {
	
	private static final int DYNAMIC_ROWS = 0;
	private static final int GRID_COLUMNS = 1;
	
	private static final int GAP_X = 10;
	private static final int GAP_Y = 10;
	
	private static final int PADDING = 25;
	
	private static final ImageIcon DESIGN_ICON = new ImageIcon(DesignSettingsPanel.class.getResource("/images/piston_icon.png"));
	
	private final IconTitledBorder titledBorder = new IconTitledBorder(DESIGN_ICON);
	private final InfoLabel presetLabel = new InfoLabel();
	private final InfoLabel defaultDelayLabel = new InfoLabel();
	private final InfoLabel instantLineCallsLabel = new InfoLabel();
	
	private final JComboBox<String> designBox = new JComboBox<String>();
	private final JButton saveButton = new JButton("+");
    private final JButton deleteButton = new JButton("-");
    private final JTextField defaultDelayField = new NumberField(5);
    private final JTextField instantLineCallsField = new NumberField(5);
    
    private MinecraftVersion currentVersion;
    
	public void setVersion(MinecraftVersion version) {
		currentVersion = version;
		refreshDesigns();
	}
	
	public DesignSettingsPanel() {
		
		App.DESIGNS.setDesignListener(this::refreshDesigns);
    	
        setLayout(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        
        setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        
        add(new DesignEntryPanel());
        add(new DefaultDelayEntryPanel());
        add(new InstantLineCallsEntryPanel());
	}
	
	private class DesignEntryPanel extends JPanel {
		
		private DesignEntryPanel() {
			
			initDesignBox();
			initButtons();
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    	
	    	JPanel designRow = new JPanel();
	    	designRow.setLayout(new BoxLayout(designRow, BoxLayout.X_AXIS));
	    	
	    	JPanel buttonColumn = new JPanel();
	    	buttonColumn.setLayout(new BoxLayout(buttonColumn, BoxLayout.Y_AXIS));
	        
			refreshDesigns();
			
			buttonColumn.add(saveButton);
			buttonColumn.add(deleteButton);
			
			designRow.add(designBox);
			designRow.add(buttonColumn);
			
	        add(presetLabel);
	        add(Box.createVerticalStrut(5));
	        add(designRow);
	        
	        refreshPlaceholders();
		}
		
		private void initDesignBox() {
	    	
	        designBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
	        designBox.setMaximumSize(new Dimension(115, 50));
	        designBox.setPrototypeDisplayValue("XXXXXXX");
	        
	        refreshDesigns();
	        
	        designBox.addActionListener(e -> {
	        	refreshPlaceholders();
	        });
		}
		
		private void initButtons() {
			
	        saveButton.setMaximumSize(new Dimension(25, 25));
	        saveButton.setPreferredSize(new Dimension(25, 25));
	        
	        deleteButton.setMaximumSize(new Dimension(25, 25));
	        deleteButton.setPreferredSize(new Dimension(25, 25));
	        
	        saveButton.addActionListener(e -> createDesignClicked());
	    	deleteButton.addActionListener(e -> deleteDesignClicked());
		}
	}
	
	private class DefaultDelayEntryPanel extends JPanel {
		
		private DefaultDelayEntryPanel() {
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    	
	    	add(defaultDelayLabel);
	    	add(Box.createVerticalStrut(5));
	        defaultDelayField.setMaximumSize(new Dimension(140, 50));
	        add(defaultDelayField); // Maybe delete the strut and maybe add init method? TODO
	        add(Box.createVerticalStrut(3));
		}
	}
	
	private class InstantLineCallsEntryPanel extends JPanel {
		
		private InstantLineCallsEntryPanel() {
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    	
	    	add(instantLineCallsLabel);
	    	add(Box.createVerticalStrut(5));
	        instantLineCallsField.setMaximumSize(new Dimension(140, 50)); // Add init method? TODO
	        add(instantLineCallsField);
		}
	}
	
    private void createDesignClicked() {
    	
    	JFrame frame = new JFrame();
    	
        frame.setTitle("Design creation");
        frame.setSize(650, 500);
        frame.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.add(new DesignCreationPanel());

        frame.setVisible(true);
    }
    
    private void deleteDesignClicked() {
    	
        String designName = (String) designBox.getSelectedItem();
        
        if (designName == null) return;

        int response = JOptionPane.showConfirmDialog(
        		SwingUtilities.getWindowAncestor(this),
                "Delete design \"" + designName + "\"?",
                "Confirm Design Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (response != JOptionPane.YES_OPTION) return;
        
        try {
			App.DESIGNS.delete(designName);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
    
    public DesignSettings parseSettings() {
    	
		String designName = designBox.getSelectedItem().toString();
		
    	//int instantLineCalls = instantLineField.getText().equals("") ? designEntry.instantLineCalls() : Integer.parseInt(instantLineField.getText().trim()); 
		int instantLineCalls = Integer.parseInt(instantLineCallsField.getText().trim()); 
		
		//int defaultGameticks = gameticksField.getText().equals("") ? designEntry.defaultDelay() : Integer.parseInt(gameticksField.getText().trim());
		int defaultDelay = Integer.parseInt(defaultDelayField.getText().trim());
    	
    	return new DesignSettings(
    			designName,
    			instantLineCalls,
    			defaultDelay);
    }
    
    public void loadSettings(DesignSettings designSettings) {
    	
    	designBox.setSelectedItem(designSettings.designName());
    	defaultDelayField.setText(String.valueOf(designSettings.defaultDelay()));
    	instantLineCallsField.setText(String.valueOf(designSettings.instantLineCalls()));
    }
    
    public void clearSettings() {
    	
	    defaultDelayField.setText("");
	    instantLineCallsField.setText("");
    }
    
	public void refreshDesigns() {
		
        designBox.removeAllItems();
        
        List<Design> compatibleDesigns = App.DESIGNS.getCompatible(currentVersion);
        
        for (Design design : compatibleDesigns) {
        	
        	designBox.addItem(design.name());
        }
        
        designBox.setSelectedIndex(designBox.getItemCount() > 0 ? 0 : -1);
        
        refreshPlaceholders();
	}
	
	private void refreshPlaceholders() {
    	
        String designName = (String) designBox.getSelectedItem();
        
    	Design design = App.DESIGNS.getDesign(designName).orElse(null);
        
        if (design != null) {
            
            String instantLinePH = String.valueOf(design.instantLineCalls());
            instantLineCallsField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, instantLinePH);
            
            String defaultDelayPH = String.valueOf(design.defaultDelay());
            defaultDelayField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, defaultDelayPH);
            
        } else {
        	
            instantLineCallsField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, null);
            defaultDelayField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, null);
        } 
	}
    
    public void updateTranslations() {
    	titledBorder.setTitle(App.TRANSLATIONS.get("settings.design"));
    	
    	presetLabel.setText(App.TRANSLATIONS.get("settings.preset"));
       	//presetLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	presetLabel.setToolTipTitle(App.TRANSLATIONS.get("settings.preset"));
    	presetLabel.setToolTipDescription(App.TRANSLATIONS.get("settings.preset.tooltip"));
    	
    	defaultDelayLabel.setText(App.TRANSLATIONS.get("settings.defaultDelay"));
       	//defaultDelayLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	defaultDelayLabel.setToolTipTitle(App.TRANSLATIONS.get("settings.defaultDelay"));
    	defaultDelayLabel.setToolTipDescription(App.TRANSLATIONS.get("settings.defaultDelay.tooltip"));
    	
    	instantLineCallsLabel.setText(App.TRANSLATIONS.get("settings.instantLineCalls"));
       	//instantLineCallsLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	instantLineCallsLabel.setToolTipTitle(App.TRANSLATIONS.get("settings.instantLineCalls"));
    	instantLineCallsLabel.setToolTipDescription(App.TRANSLATIONS.get("settings.instantLineCalls.tooltip"));
    }
}
