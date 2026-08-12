package com.cracker.gui.components;

import javax.swing.ImageIcon;
import javax.swing.JCheckBox;

@SuppressWarnings("serial")
public class LeverCheckBox extends JCheckBox {
	
  private static final ImageIcon ON_ICON = new ImageIcon(LeverCheckBox.class.getResource("/images/litlamp_icon.png"));
  private static final ImageIcon OFF_ICON = new ImageIcon(LeverCheckBox.class.getResource("/images/unlitlamp_icon.png"));
  
  public LeverCheckBox() {
	  
	super();
	
    setIcon(OFF_ICON);
    setSelectedIcon(ON_ICON);

    setBorderPainted(false);
    setContentAreaFilled(false);
    setFocusPainted(false);
  }
  
  public LeverCheckBox(String name) {

	this();

	setText(name);
  }
}
