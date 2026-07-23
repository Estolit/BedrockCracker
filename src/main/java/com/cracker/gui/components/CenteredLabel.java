package com.cracker.gui.components;

import javax.swing.JLabel;

@SuppressWarnings("serial")
public class CenteredLabel extends JLabel {
	  
	public CenteredLabel(String text) {
		
		super(text);
		
		setAlignmentX(JLabel.CENTER_ALIGNMENT);
	}
}
