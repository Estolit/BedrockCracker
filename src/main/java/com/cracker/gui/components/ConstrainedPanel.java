package com.cracker.gui.components;

import java.awt.Dimension;

import javax.swing.BoxLayout;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public class ConstrainedPanel extends JPanel {

	public ConstrainedPanel(JPanel panel, int maxX, int maxY) {

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setMaximumSize(new Dimension(maxX, maxY));
    add(panel);
	}
}
