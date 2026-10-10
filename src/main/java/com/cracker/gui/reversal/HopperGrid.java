package com.cracker.gui.reversal;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.cracker.exception.AppException;
import com.cracker.gui.components.NumberField;
import com.cracker.manipulation.Reversal;
import com.cracker.minecraft.BlockPos;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.OperationKey;
import com.formdev.flatlaf.FlatClientProperties;

@SuppressWarnings("serial")
public class HopperGrid extends JPanel {
	
    private static final int GRID_ROWS = 4;
    private static final int GRID_COLUMNS = 4;

    private static final int GAP_X = 12;
    private static final int GAP_Y = 12;
    
    private final NumberField[] hopperFields = new NumberField[Reversal.HOPPERS];
    private final NumberField[] hopperPosXFields = new NumberField[Reversal.HOPPERS];
    private final NumberField[] hopperPosYFields = new NumberField[Reversal.HOPPERS];
    private final NumberField[] hopperPosZFields = new NumberField[Reversal.HOPPERS];
    
    private final Random testRandom = new Random();
    
    private boolean useCoordinates;
    
    public void setUseCoordinates(boolean useCoordinates) {
    	this.useCoordinates = useCoordinates;
    	refreshPlaceholders();
    }
	
	public HopperGrid() {
		
    	setLayout(new GridLayout(GRID_ROWS, GRID_COLUMNS, GAP_X, GAP_Y));
	    
	    for (int i = 0; i < Reversal.HOPPERS; i++) {
    		
    		add(new HopperCell(i));
    	}
	    refreshPlaceholders();
    }
	
	private class HopperCell extends JPanel {
		
		private HopperCell(int index) {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			
			add(new HopperField(index));
			add(Box.createVerticalStrut(6));
		    add(new HopperCoordinates(index));
		}
	}
    
    private class HopperField extends NumberField {
    	
    	private HopperField(int index) {
    		
    		super(10);
    		
    	    setAlignmentX(JTextField.CENTER_ALIGNMENT);
    	    
    	    JPanel leadingComponent = new JPanel();
    	    leadingComponent.setLayout(new BoxLayout(leadingComponent, BoxLayout.X_AXIS));
    	    leadingComponent.setOpaque(false);
    	    
    	    JLabel indexLabel = new JLabel(Integer.toString(index + 1));
    		indexLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground;");
    	    indexLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
    	    indexLabel.setPreferredSize(new Dimension(20,20));
    	    
    	    leadingComponent.add(Box.createHorizontalStrut(3));
    	    leadingComponent.add(indexLabel);
    	    leadingComponent.add(Box.createHorizontalStrut(3));
    	    leadingComponent.add(new JSeparator(SwingConstants.VERTICAL));
    	    
    	    putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT, leadingComponent);
    	    
    	    hopperFields[index] = this;

    	    addKeyListener(new HopperKeyAdapter(index, HopperKeyAdapter.FieldType.HOPPER));
    	}
    }
    
    private class HopperCoordinates extends JPanel {
    	
    	private HopperCoordinates(int index) {
    		
    		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
    		
    		setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    		
    		NumberField hopperPosXField = new NumberField(2);
    		NumberField hopperPosYField = new NumberField(2);
    		NumberField hopperPosZField = new NumberField(2);
    		
    		hopperPosXField.putClientProperty(FlatClientProperties.STYLE, "foreground: $Field.disabledForeground;");
    		hopperPosYField.putClientProperty(FlatClientProperties.STYLE, "foreground: $Field.disabledForeground;");
			hopperPosZField.putClientProperty(FlatClientProperties.STYLE, "foreground: $Field.disabledForeground;");
    		hopperPosXField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    		hopperPosYField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    		hopperPosZField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    		
    		hopperPosXFields[index] = hopperPosXField;
    		hopperPosYFields[index] = hopperPosYField;
    		hopperPosZFields[index] = hopperPosZField;
    		
    		add(hopperPosXField);
    		add(hopperPosYField);
    		add(hopperPosZField);
    		
    		hopperPosXField.addKeyListener(new HopperKeyAdapter(index, HopperKeyAdapter.FieldType.X));
    		hopperPosYField.addKeyListener(new HopperKeyAdapter(index, HopperKeyAdapter.FieldType.Y));
    		hopperPosZField.addKeyListener(new HopperKeyAdapter(index, HopperKeyAdapter.FieldType.Z));
    	}
    }
    
    private class HopperKeyAdapter extends KeyAdapter {
    	
    	private enum FieldType {
    		HOPPER,
    		X,
    		Y,
    		Z
    	}
    	
    	private final int index;
    	private final FieldType type;
    	
    	private HopperKeyAdapter(int index, FieldType type) {
    		this.index = index;
    		this.type = type;
    	}
    	
        @Override
        public void keyPressed(KeyEvent e) {

            switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> right();
                case KeyEvent.VK_LEFT -> left();
                case KeyEvent.VK_RIGHT -> right();
                case KeyEvent.VK_UP -> up();
                case KeyEvent.VK_DOWN -> down();
                
                default -> { return; }
            }
            e.consume();
        }
        
        private void right() {
        	switch (type) {
        		case HOPPER -> { if (index < Reversal.HOPPERS - 1) hopperFields[index + 1].requestFocus(); }
        		case X -> { hopperPosYFields[index].requestFocus(); }
        		case Y -> { hopperPosZFields[index].requestFocus(); }
        		case Z -> { if (index < Reversal.HOPPERS - 1) hopperPosXFields[index + 1].requestFocus(); }
        	}
        }
        
        private void left() {
        	switch (type) {
        		case HOPPER -> { if (index > 0) hopperFields[index - 1].requestFocus(); }
        		case X -> { if (index > 0) hopperPosZFields[index - 1].requestFocus(); }
        		case Y -> { hopperPosXFields[index].requestFocus(); }
        		case Z -> { hopperPosYFields[index].requestFocus(); }
        	}
        }
        
        private void up() {
        	switch (type) {
        		case HOPPER -> { if (index >= GRID_COLUMNS) hopperFields[index - GRID_COLUMNS].requestFocus(); }
        		case X -> { if (index >= GRID_COLUMNS) hopperPosXFields[index - GRID_COLUMNS].requestFocus(); }
        		case Y -> { if (index >= GRID_COLUMNS) hopperPosYFields[index - GRID_COLUMNS].requestFocus(); }
        		case Z -> { if (index >= GRID_COLUMNS) hopperPosZFields[index - GRID_COLUMNS].requestFocus(); }
        	}
        }
        
        private void down() {
        	switch (type) {
				case HOPPER -> { if (index < Reversal.HOPPERS - GRID_COLUMNS - 1) hopperFields[index + GRID_COLUMNS].requestFocus(); }
				case X -> { if (index < Reversal.HOPPERS - GRID_COLUMNS - 1) hopperPosXFields[index + GRID_COLUMNS].requestFocus(); }
				case Y -> { if (index < Reversal.HOPPERS - GRID_COLUMNS - 1) hopperPosYFields[index + GRID_COLUMNS].requestFocus(); }
				case Z -> { if (index < Reversal.HOPPERS - GRID_COLUMNS - 1) hopperPosZFields[index + GRID_COLUMNS].requestFocus(); }
			}
        }
	}
    
    public List<Integer> generateReadings() throws AppException {
    	List<Integer> readings = parseReadings();
    	
    	if(!useCoordinates) return readings;
    	
    	List<BlockPos> coordinates = parseCoordinates();
    	
    	Map<BlockPos, Integer> map = new HashMap<>(128); // Hardcoded table size, based on the number of block entities in the chunk TODO
    	
        for (int i = 0; i < Reversal.HOPPERS; i++) {
            map.put(coordinates.get(i), readings.get(i));
        }
        
        for (BlockPos key : map.keySet()) {
        	System.out.println(key.x + ", " + key.y + ", " + key.z);
        }

        return new ArrayList<>(map.values());
    }
    
    private List<Integer> parseReadings() throws AppException {
    	
    	try {
	        List<Integer> readings = new ArrayList<>();
	
		    for (int i = 0; i < Reversal.HOPPERS; i++) {
				readings.add(Integer.valueOf(hopperFields[i].getText().trim()));
		    }
	
	        return readings;
	        
	    } catch (NumberFormatException e) {
	    	throw new AppException(
	    			OperationKey.PARSE_GUI,
	    			ErrorKey.INVALID_NUMBER_FORMAT,
	    			e
	    		);
	    }
    }
    
    public List<BlockPos> parseCoordinates() throws AppException {
    	
    	if (!useCoordinates) return List.of();
    	
    	try {
    		List<BlockPos> coords = new ArrayList<>();
	
		    for (int i = 0; i < Reversal.HOPPERS; i++) {
				int x = Integer.valueOf(hopperPosXFields[i].getText().trim());
				int y = Integer.valueOf(hopperPosYFields[i].getText().trim());
				int z = Integer.valueOf(hopperPosZFields[i].getText().trim());
				
				int localX = x & 15;
				int localZ = z & 15;
				
				coords.add(new BlockPos(localX, y, localZ)); // use new BlockPos(x, y, z) instead in 1.8 TODO
		    }
	
	        return coords;
	        
	    } catch (NumberFormatException e) {
	    	throw new AppException(
	    			OperationKey.PARSE_GUI,
	    			ErrorKey.INVALID_NUMBER_FORMAT,
	    			e
	    		);
	    }
    }
    
    public void loadCoordinates(List<BlockPos> coordinates) {
    	
    	if (coordinates.size() != Reversal.HOPPERS) return;
    	
    	for (int i = 0; i < Reversal.HOPPERS; i++) {
    		hopperPosXFields[i].setText(Integer.toString(coordinates.get(i).x));
    		hopperPosYFields[i].setText(Integer.toString(coordinates.get(i).y));
    		hopperPosZFields[i].setText(Integer.toString(coordinates.get(i).z));
    	}
    }
    
    public void fillRandomly() {
        
	    for (int i = 0; i < Reversal.HOPPERS; i++) {
    		hopperFields[i].setText(Integer.toString(testRandom.nextInt(16)));
	    }
    }
    
    public void clear() {
    	
	    for (int i = 0; i < Reversal.HOPPERS; i++) {
    		hopperFields[i].setText("");
    		hopperPosXFields[i].setText("");
    		hopperPosYFields[i].setText("");
			hopperPosZFields[i].setText("");
	    }
    }
    
    private void refreshPlaceholders() {
    	
    	String placeholderX = useCoordinates ? "X" : "-";
    	String placeholderY = useCoordinates ? "Y" : "-";
    	String placeholderZ = useCoordinates ? "Z" : "-";
    	
	    for (int i = 0; i < Reversal.HOPPERS; i++) {
			hopperPosXFields[i].putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholderX);
			hopperPosYFields[i].putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholderY);
			hopperPosZFields[i].putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholderZ);
			hopperPosXFields[i].setEnabled(useCoordinates);
			hopperPosYFields[i].setEnabled(useCoordinates);
			hopperPosZFields[i].setEnabled(useCoordinates);
	    }
    }
	
}
