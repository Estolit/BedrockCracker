package com.cracker.gui.reversal;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.cracker.exception.AppException;
import com.cracker.gui.components.InfoLabel;
import com.cracker.gui.components.NumberField;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.MessageKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;
import com.formdev.flatlaf.FlatClientProperties;

@SuppressWarnings("serial")
public class HopperHeader extends JPanel {
	
	private static final int PADDING = 10;
	
    private final InfoLabel hopperInfoLabel = new InfoLabel();
    private final InfoLabel useCoordsInfoLabel = new InfoLabel();
    private final JLabel tileEntitiesLabel = new JLabel();
    private final InfoLabel tileEntitiesInfoLabel = new InfoLabel();
    
    private final JCheckBox useCoordsCheck = new JCheckBox();
    private final JTextField tileEntitiesField = new NumberField(5);
    
    private Consumer<Boolean> useCoordsListener;
    
    public void setUseCoordsListener(Consumer<Boolean> listener) {
    	useCoordsListener = listener;
    }
    
    public HopperHeader() {
    	
    	setLayout(new BorderLayout());
    	setBorder(BorderFactory.createEmptyBorder(PADDING, 0, PADDING, 0));
    	
    	JPanel useCoordsPanel = new JPanel();
    	useCoordsPanel.setLayout(new BoxLayout(useCoordsPanel, BoxLayout.Y_AXIS));
    	useCoordsPanel.add(new UseCoordsPanel());
    	useCoordsPanel.add(new TileEntitiesPanel());
    	
    	add(hopperInfoLabel, BorderLayout.WEST);
    	add(useCoordsPanel, BorderLayout.EAST);
    }
    
    private class UseCoordsPanel extends JPanel {
    	
    	private UseCoordsPanel() {
    		
    		refreshPlaceholders();
    		
    		setLayout(new FlowLayout(FlowLayout.RIGHT));
    		
    		useCoordsCheck.setHorizontalTextPosition(SwingConstants.LEFT);
    		
    		add(useCoordsCheck);
    		add(useCoordsInfoLabel);
    		
    		useCoordsCheck.addActionListener(e -> {
    			useCoordsListener.accept(useCoordsCheck.isSelected());
    			refreshPlaceholders();
	        });
    	}
    }
    
    private class TileEntitiesPanel extends JPanel {
    	
    	private TileEntitiesPanel() {
    		
    		setLayout(new FlowLayout(FlowLayout.RIGHT));
    		
    		add(tileEntitiesLabel);
    		add(tileEntitiesField);
    		add(tileEntitiesInfoLabel);
    	}
    }
    
    public boolean getUseCoordinates() {
    	return useCoordsCheck.isSelected();
    }
    
    public int getTileEntities() throws AppException {
    	try {
        	return Integer.parseInt(tileEntitiesField.getText().trim());
	        
	    } catch (NumberFormatException e) {
	    	throw new AppException(
	    			OperationKey.PARSE_GUI,
	    			ErrorKey.INVALID_NUMBER_FORMAT,
	    			e
	    		);
	    }
    }
    
    public void loadSettings(Boolean useCoordinates, Integer tileEntities) {
    	useCoordsCheck.setSelected(useCoordinates);
    	useCoordsListener.accept(useCoordinates);
    	refreshPlaceholders();
    	tileEntitiesField.setText(Integer.toString(tileEntities));
    }
    
    private void refreshPlaceholders() {
		tileEntitiesField.setEnabled(useCoordsCheck.isSelected());
		tileEntitiesField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, !useCoordsCheck.isSelected() ? "-" : "");
    }
    
    public void updateTranslations() {
    	
	    hopperInfoLabel.setText(Translations.INSTANCE.get(MessageKey.HOPPER_READINGS));
	    hopperInfoLabel.setToolTipIcon(null);
	    hopperInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.HOPPER_READINGS));
	    hopperInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.HOPPER_READINGS.tooltipKey()));
	    
	    useCoordsCheck.setText(Translations.INSTANCE.get(MessageKey.USE_COORDINATES));
	    useCoordsInfoLabel.setToolTipIcon(null);
	    useCoordsInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.USE_COORDINATES));
	    useCoordsInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.USE_COORDINATES.tooltipKey()));
	    
	    tileEntitiesLabel.setText(Translations.INSTANCE.get(MessageKey.TILE_ENTITIES));
	    tileEntitiesInfoLabel.setToolTipIcon(null);
	    tileEntitiesInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.TILE_ENTITIES));
	    tileEntitiesInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.TILE_ENTITIES.tooltipKey()));
    }
}
