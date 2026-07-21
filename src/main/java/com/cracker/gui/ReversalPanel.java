package com.cracker.gui;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

@SuppressWarnings("serial")
public class ReversalPanel extends JPanel {
	
	private AppWindow mainWindow;
	
	private final List<JTextField> hopperFields = new ArrayList<>();
	
	public JButton runButton;
	private JButton clearButton;
	private JButton testButton;
	
	public void setDevMode(boolean enabled) { testButton.setVisible(enabled); }
	
	/*
	 * Reversal tab.
	 * 
	 * bla bla bla
	 */

    public ReversalPanel(AppWindow mw) {
    	
    	mainWindow = mw;
    	
    	final int PADDING = 10;
    	
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        
        add(SwingUtil.getScrollPane(createHopperGrid()));
        
        add(new ButtonPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createHopperGrid() {
    	
    	final int TOTAL_CELLS = 16;
    	
    	final int GAP_X = 3;
    	final int GAP_Y = 6;
    	
    	final int PADDING = 40;
    	
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        grid.setMaximumSize(new Dimension(650, 550));
        
        GridBagConstraints gbc = new GridBagConstraints();
        
        gbc.insets = new Insets(GAP_Y, GAP_X, GAP_Y, GAP_X);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        
        for (int i = 0; i < TOTAL_CELLS; i++) {
            gbc.gridx = i % 4;
            gbc.gridy = i / 4;
            
            JPanel cell = new JPanel();
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            JLabel label = new JLabel("Hopper " + (i + 1));
            label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            JTextField field = SwingUtil.createNumberField(4);
            field.setAlignmentX(JTextField.CENTER_ALIGNMENT);
            hopperFields.add(field);
            
            field.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    int index = hopperFields.indexOf(field);
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    	
                        if (index < hopperFields.size() - 1) {
                            hopperFields.get(index + 1).requestFocus();
                        }
                        
                        e.consume();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_LEFT && index > 0) {
                        hopperFields.get(index - 1).requestFocus();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_RIGHT && index < hopperFields.size() - 1) {
                        hopperFields.get(index + 1).requestFocus();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_UP && index >= 4) {
                        hopperFields.get(index - 4).requestFocus();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_DOWN && index < hopperFields.size() - 4) {
                        hopperFields.get(index + 4).requestFocus();
                    }
                }
            });
            
            cell.add(label);
            cell.add(Box.createVerticalStrut(5));
            cell.add(field);
            grid.add(cell, gbc);
        }
        
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.add(grid);
        
        return wrapper;
    }
    
    public List<Integer> getReadings() {
    	
        List<Integer> readings = new ArrayList<>();
        
        for (JTextField field : hopperFields) {
            readings.add(Integer.valueOf(field.getText().trim()));
        }
        
        return readings;
    }
    
	private class ButtonPanel extends JPanel {
    	
    	private ButtonPanel() {

            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            
            JPanel bottomPanel = new JPanel(new BorderLayout());
            
            JPanel buttonPanel = new JPanel();
            	
        	runButton = new JButton("Run");
            clearButton = new JButton("Clear");
            testButton = new JButton("?");

            runButton.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/images/lever_off.png")).getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH)));

            runButton.setPressedIcon(new ImageIcon(new ImageIcon(getClass().getResource("/images/lever_on.png")).getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH)));

            clearButton.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/images/tnt.png")).getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH)));

            testButton.setVisible(false);
            
            buttonPanel.add(runButton);
            buttonPanel.add(clearButton);
            
            JPanel testPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            testPanel.add(testButton);
            
            bottomPanel.add(buttonPanel, BorderLayout.EAST);
            bottomPanel.add(testPanel, BorderLayout.WEST);
            
            clearButton.addActionListener(e -> clearClicked());
            testButton.addActionListener(e -> testClicked());
            runButton.addActionListener(e -> mainWindow.runClicked());
            
            add(Box.createVerticalStrut(5));
            add(new JSeparator());
            add(Box.createVerticalStrut(10));
            add(bottomPanel);  
    	}
    }
	
    private void clearClicked() {
        clearButton.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/images/tnt.gif")).getImage().getScaledInstance(22, 24, Image.SCALE_DEFAULT)));

        int response = JOptionPane.showConfirmDialog(
        	SwingUtilities.getWindowAncestor(this),
            "Are you sure you want to clear all fields in this tab?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION
        );
        if (response != JOptionPane.YES_OPTION) {
            clearButton.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/images/tnt.png")).getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH)));

            return;
        }
        clearButton.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/images/explosion.gif")).getImage().getScaledInstance(24, 24, Image.SCALE_DEFAULT)));

        for (JTextField field : hopperFields) {
            field.setText("");
        }

        mainWindow.setStatus("Cleared");
        new javax.swing.Timer(1300, e -> clearButton.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/images/tnt.png")).getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH)))).start();

    }
    
    private void testClicked() {
    	
        int response = JOptionPane.showConfirmDialog(
            	SwingUtilities.getWindowAncestor(this),
                "This will fill every cell with randomly generated values. Proceed?",
                "Confirm Reversal Autofill",
                JOptionPane.YES_NO_OPTION
            );
            if (response != JOptionPane.YES_OPTION) {
                return;
            }
    		
		Random testRandom = new Random();
		
        for (JTextField field : hopperFields) {
            field.setText(Integer.toString(testRandom.nextInt(16)));
        }
    	
    }
}
