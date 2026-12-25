package com.cracker.gui.settings;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.cracker.design.Design;
import com.cracker.design.DesignStorage;
import com.cracker.exception.AppException;
import com.cracker.exception.ExceptionHandler;
import com.cracker.gui.components.IconTitledBorder;
import com.cracker.gui.components.InfoLabel;
import com.cracker.gui.components.NumberField;
import com.cracker.gui.dialog.DesignCreationDialog;
import com.cracker.gui.dialog.InfoDialog;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.settings.DesignSettings;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.MessageKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;
import com.formdev.flatlaf.FlatClientProperties;

@SuppressWarnings("serial")
public class DesignSettingsPanel extends JPanel {
	
	private static final int DYNAMIC_ROWS = 0;
	private static final int GRID_COLUMNS = 1;
	
	private static final int GAP_X = 10;
	private static final int GAP_Y = 10;
	
	private static final int PADDING = 10;
	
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
    private HashMap<String, Design> availableDesigns = new HashMap<String, Design>();
    
	public void setVersion(MinecraftVersion version) {
		currentVersion = version;
		refreshDesigns();
	}
	
	public DesignSettingsPanel() {
		
		DesignStorage.INSTANCE.setDesignListener(this::refreshDesigns);
    	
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
			
			buttonColumn.add(saveButton);
			buttonColumn.add(deleteButton);
			
			designRow.add(designBox);
			designRow.add(buttonColumn);
			
	        add(presetLabel);
	        add(Box.createVerticalStrut(5));
	        add(designRow);
		}
		
		private void initDesignBox() {
			designBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
			designBox.setMaximumSize(new Dimension(115, 50));
			designBox.setPrototypeDisplayValue("XXXXXXX");

			refreshDesigns();

			designBox.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
				@Override
				public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
					try {
						DesignStorage.INSTANCE.init();
					} catch (AppException ex) {
						ExceptionHandler.handle(ex);
					}
				}
				@Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
				@Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
			});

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
    	DesignCreationDialog.display();
    }
    
    private void deleteDesignClicked() {
    	try {
	        String designName = (String) designBox.getSelectedItem();
	        
	        if (designName == null) return;
	
	        boolean confirmation = InfoDialog.display(
	        		Translations.INSTANCE.get(OperationKey.DELETE_DESIGN),
	        		Translations.INSTANCE.get(OperationKey.DELETE_DESIGN.confirmationKey()),
	        		Translations.INSTANCE.get(OperationKey.DELETE_DESIGN.confirmationMessageKey(), designName),
	        		InfoDialog.Type.CONFIRMATION
	        );
	
	        if (!confirmation) return;
	        
			DesignStorage.INSTANCE.delete(designName);
			
    	} catch (AppException e) {
    		ExceptionHandler.handle(e);
    	}
    }
    
    public DesignSettings parseSettings() throws AppException {
    	try {
    		String designName;
    		int defaultDelay;
    		int instantLineCalls;
    		
    		Design design;
    		if (!availableDesigns.isEmpty()) {
    			
    			designName = (String) designBox.getSelectedItem().toString();
    			design = availableDesigns.get(designName);
    	    	defaultDelay = defaultDelayField.getText().equals("") ? design.defaultDelay() : Integer.parseInt(defaultDelayField.getText().trim());
    	    	instantLineCalls = instantLineCallsField.getText().equals("") ? design.instantLineCalls() : Integer.parseInt(instantLineCallsField.getText().trim());
    	    	
    		} else {
    			
    			designName = null;
    			defaultDelay = Integer.parseInt(defaultDelayField.getText().trim());
    			instantLineCalls = Integer.parseInt(instantLineCallsField.getText().trim()); 
    		}
	    	
	    	return new DesignSettings(
	    			designName,
	    			defaultDelay,
	    			instantLineCalls);
	    
	    } catch (NumberFormatException e) {
	    	throw new AppException(
	    			OperationKey.PARSE_GUI,
	    			ErrorKey.INVALID_NUMBER_FORMAT,
	    			e
	    		);
	    }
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
		Object prev = designBox.getSelectedItem();

		availableDesigns.clear();
		designBox.removeAllItems();
		
		List<Design> compatibleDesigns = DesignStorage.INSTANCE.getCompatible(currentVersion);
		
		for (Design design : compatibleDesigns) {
			availableDesigns.put(design.name(), design);
			designBox.addItem(design.name());
		}
		
		if (prev != null && availableDesigns.containsKey(prev)) {
			designBox.setSelectedItem(prev);
		} else {
			designBox.setSelectedIndex(designBox.getItemCount() > 0 ? 0 : -1);
		}
		
		refreshPlaceholders();
	}

	
	private void refreshPlaceholders() {
    	if (availableDesigns.isEmpty()) {
		    instantLineCallsField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, null);
		    defaultDelayField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, null);
		    
		} else {
			Design design = availableDesigns.get((String) designBox.getSelectedItem());
			
		    String instantLinePH = String.valueOf(design.instantLineCalls());
		    instantLineCallsField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, instantLinePH);
		    
		    String defaultDelayPH = String.valueOf(design.defaultDelay());
		    defaultDelayField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, defaultDelayPH);
		}
	}
    
    public void updateTranslations() {
    	titledBorder.setTitle(Translations.INSTANCE.get(MessageKey.DESIGN));
    	
    	presetLabel.setText(Translations.INSTANCE.get(MessageKey.PRESET));
       	//presetLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	presetLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.PRESET));
    	presetLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.PRESET.tooltipKey()));
    	
    	defaultDelayLabel.setText(Translations.INSTANCE.get(MessageKey.DEFAULT_DELAY));
       	//defaultDelayLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	defaultDelayLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.DEFAULT_DELAY));
    	defaultDelayLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.DEFAULT_DELAY.tooltipKey()));
    	
    	instantLineCallsLabel.setText(Translations.INSTANCE.get(MessageKey.INSTANT_LINE_CALLS));
       	//instantLineCallsLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	instantLineCallsLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.INSTANT_LINE_CALLS));
    	instantLineCallsLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.INSTANT_LINE_CALLS.tooltipKey()));
    }
}
