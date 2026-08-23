package com.cracker.gui.reversal;

import java.awt.BorderLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JPanel;

import com.cracker.gui.components.InfoLabel;
import com.cracker.translation.MessageKey;
import com.cracker.translation.Translations;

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
    	
	    hopperInfoLabel.setText(Translations.INSTANCE.get(MessageKey.HOPPER_READINGS));
	    hopperInfoLabel.setToolTipIcon(null);
	    hopperInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.HOPPER_READINGS));
	    hopperInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.HOPPER_READINGS_TOOLTIP));
	    
	    useCoordsCheck.setText(Translations.INSTANCE.get(MessageKey.USE_COORDINATES));
    }
}
