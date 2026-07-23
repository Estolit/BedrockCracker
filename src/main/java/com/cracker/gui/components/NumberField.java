package com.cracker.gui.components;

import java.awt.Dimension;

import javax.swing.JTextField;

@SuppressWarnings("serial")
public class NumberField extends JTextField {
	  
	public NumberField(int columns) {
		
		super(columns);
		
		setHorizontalAlignment(JTextField.CENTER);
	    Dimension pref = getPreferredSize();
	    setMaximumSize(new Dimension(pref.width * 3, pref.height * 4));
	    
	    addKeyListener(new java.awt.event.KeyAdapter() {
	    	
	        @Override
	        public void keyTyped(java.awt.event.KeyEvent e) {
	        	
	          char c = e.getKeyChar();
	          
	          if (!Character.isDigit(c) && c != '-' && c != '\b') e.consume();
	        }
	      }
	    );
	}
}
