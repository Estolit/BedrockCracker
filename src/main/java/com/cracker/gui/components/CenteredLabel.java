package com.cracker.gui.components;

import javax.swing.JLabel;

@SuppressWarnings("serial")
public class CenteredLabel extends JLabel {
	
	public CenteredLabel() {
		super();
		
		setAlignmentX(JLabel.CENTER_ALIGNMENT);
	}
	  
	public CenteredLabel(String text) {
		this();
		
		setText(text);
	}
}