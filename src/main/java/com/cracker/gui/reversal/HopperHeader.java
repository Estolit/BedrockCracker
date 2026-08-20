package com.cracker.gui.reversal;

import java.awt.BorderLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JPanel;

import com.cracker.App;
import com.cracker.gui.components.InfoLabel;

@SuppressWarnings("serial")
public class HopperHeader extends JPanel {
	
	private static final int PADDING = 10;
	
    private final InfoLabel hopperInfoLabel = new InfoLabel();
    private final JCheckBox useCoordsCheck = new JCheckBox();
    
    private Consumer<Boolean> useCoordsListener;
    
    public void setUseCoordsListener(Consumer<Boolean> listener) {
    	useCoordsListener = listener;
    }
    
    public HopperHeader() {
    	
    	setLayout(new BorderLayout());
    	setBorder(BorderFactory.createEmptyBorder(PADDING, 0, PADDING, 0));
    	
    	useCoordsCheck.addActionListener(e -> useCoordsListener.accept(useCoordsCheck.isSelected()));
    	
    	add(hopperInfoLabel, BorderLayout.WEST);
    	add(useCoordsCheck, BorderLayout.EAST);
    }
    
    public void updateTranslations() {
    	
	    hopperInfoLabel.setText(App.TRANSLATIONS.get("reversal.hopperReadings"));
	    hopperInfoLabel.setToolTipIcon(null);
	    hopperInfoLabel.setToolTipTitle(App.TRANSLATIONS.get("reversal.hopperReadings"));
	    hopperInfoLabel.setToolTipDescription(App.TRANSLATIONS.get("reversal.hopperReadings.tooltip"));
	    
	    useCoordsCheck.setText(App.TRANSLATIONS.get("reversal.useCoordinates"));
    }
}
