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
import javax.swing.JTextField;

import com.cracker.exception.AppException;
import com.cracker.gui.components.IconTitledBorder;
import com.cracker.gui.components.InfoLabel;
import com.cracker.gui.components.NumberField;
import com.cracker.settings.PillarSettings;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.MessageKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;
import com.cracker.minecraft.BlockPos;
import com.formdev.flatlaf.FlatClientProperties;

@SuppressWarnings("serial")
public class PillarSettingsPanel extends JPanel {
	
	private static final int DYNAMIC_ROWS = 0;
	private static final int GRID_COLUMNS = 1;
	
	private static final int GAP_X = 10;
	private static final int GAP_Y = 10;
	
	private static final int PADDING = 25;
	
	private static final ImageIcon PILLAR_ICON = new ImageIcon(PillarSettingsPanel.class.getResource("/images/crystal_icon.png"));
	
	private final IconTitledBorder titledBorder = new IconTitledBorder(PILLAR_ICON);
	private final InfoLabel endstoneHeightLabel = new InfoLabel();
	private final InfoLabel pillarWidthLabel = new InfoLabel();
	private final InfoLabel bedrockPosLabel = new InfoLabel();
	
	private final JTextField endstoneHeightField = new NumberField(5);
	private final JCheckBox widthEnabledCheck = new JCheckBox();
	private final JComboBox<Integer> widthBox = new JComboBox<Integer>(new Integer[]{3, 5, 7, 9});
	private final JTextField bedrockXField = new NumberField(4);
	private final JTextField bedrockYField = new NumberField(4);
	private final JTextField bedrockZField = new NumberField(4);
	
	public PillarSettingsPanel() {
    	
        setLayout(new GridLayout(DYNAMIC_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
        
        setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        
        add(new EndstoneHeightEntryPanel());
        add(new WidthEntryPanel());
        add(new BedrockPosEntryPanel());
		
	}
	
	private class EndstoneHeightEntryPanel extends JPanel {
		
		private EndstoneHeightEntryPanel() {
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    	
	        add(endstoneHeightLabel);
	        add(Box.createVerticalStrut(5));
	        endstoneHeightField.setMaximumSize(new Dimension(140, 50));
	        add(endstoneHeightField); // Same as in design shi TODO
	        add(Box.createVerticalStrut(5));
		}
	}
	
	private class WidthEntryPanel extends JPanel {
		
		private WidthEntryPanel() {
			
			initWidthBox();
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	        
	        JPanel widthRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
	        widthRow.add(widthEnabledCheck);
	        widthRow.add(widthBox);
	        
	        add(pillarWidthLabel);
	        add(Box.createVerticalStrut(5));
	        add(widthRow);
	        add(Box.createVerticalStrut(12)); //What the hell is this TODO
		}
		
		private void initWidthBox() { //TODO
			
	        widthBox.setSelectedIndex(-1);
	        widthBox.setMaximumSize(new Dimension(50, 25));
	        widthBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
	        widthBox.setAlignmentX(JTextField.CENTER_ALIGNMENT);
	        widthBox.setEnabled(false);
	        widthEnabledCheck.addActionListener(e -> {
	        	widthBox.setEnabled(widthEnabledCheck.isSelected());
	        });
		}
	}
	
	private class BedrockPosEntryPanel extends JPanel {
		
		private BedrockPosEntryPanel() {
			
	    	setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    	
	        JPanel bedrockRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
	        bedrockXField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "X");
	        bedrockYField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Y");
	        bedrockZField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Z");
	        bedrockRow.add(bedrockXField);
	        bedrockRow.add(bedrockYField);
	        bedrockRow.add(bedrockZField);
	        
	    	add(bedrockPosLabel);
	    	add(Box.createVerticalStrut(5));
	        add(bedrockRow);
		}
	}
	
	public PillarSettings parseSettings() throws AppException {
		try {
			BlockPos bedrockPos = new BlockPos(
					bedrockXField.getText().trim().equals("-0") ? -16 : Integer.parseInt(bedrockXField.getText().trim()),
					Integer.parseInt(bedrockYField.getText().trim()),
					bedrockZField.getText().trim().equals("-0") ? -16 : Integer.parseInt(bedrockZField.getText().trim()));
			
			boolean forceWidth = widthEnabledCheck.isSelected();
			
			int pillarWidth = widthEnabledCheck.isSelected() ? (Integer) widthBox.getSelectedItem() : 0;
			
			int endstoneHeight = Integer.parseInt(endstoneHeightField.getText().trim());
	    	
	    	return new PillarSettings(
	    			bedrockPos,
	    			forceWidth,
	    			pillarWidth,
	    			endstoneHeight);
	    	
	    } catch (NumberFormatException e) {
	    	throw new AppException(
	    			OperationKey.PARSE_GUI,
	    			ErrorKey.INVALID_NUMBER_FORMAT,
	    			e
	    		);
	    }
	}
	
	public void loadSettings(PillarSettings pillarSettings) {
		
		endstoneHeightField.setText(String.valueOf(pillarSettings.endstoneHeight()));
		widthEnabledCheck.setSelected(pillarSettings.forceWidth());
		widthBox.setSelectedItem(pillarSettings.pillarWidth());
		bedrockXField.setText(String.valueOf(pillarSettings.bedrockPos().x));
		bedrockYField.setText(String.valueOf(pillarSettings.bedrockPos().y));
		bedrockZField.setText(String.valueOf(pillarSettings.bedrockPos().z));
	}
	
	public void clearSettings() {
		
	    endstoneHeightField.setText("");
	    widthEnabledCheck.setSelected(false);
	    widthBox.setSelectedIndex(-1);
	    bedrockXField.setText("");
	    bedrockYField.setText("");
	    bedrockZField.setText("");
	}
	
	public void updateTranslations() {
    	titledBorder.setTitle(Translations.INSTANCE.get(MessageKey.PILLAR));
    	
    	endstoneHeightLabel.setText(Translations.INSTANCE.get(MessageKey.ENDSTONE_HEIGHT));
    	//endstoneHeightLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	endstoneHeightLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.ENDSTONE_HEIGHT));
    	endstoneHeightLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.ENDSTONE_HEIGHT.tooltipKey()));
    	
    	pillarWidthLabel.setText(Translations.INSTANCE.get(MessageKey.PILLAR_WIDTH));
    	//pillarWidthLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	pillarWidthLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.PILLAR_WIDTH));
    	pillarWidthLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.PILLAR_WIDTH.tooltipKey()));
    	
    	bedrockPosLabel.setText(Translations.INSTANCE.get(MessageKey.BEDROCK_POS));
    	//bedrockPosLabel.setToolTipIcon(new ImageIcon(getClass().getResource("/images/tile_dark.png")));
    	bedrockPosLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.BEDROCK_POS));
    	bedrockPosLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.BEDROCK_POS.tooltipKey()));
	}
}
