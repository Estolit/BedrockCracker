package com.cracker.gui.components;

import java.awt.Graphics;

import javax.swing.JPanel;

@SuppressWarnings("serial")
public class TransparentPanel extends JPanel {

  public TransparentPanel() {
    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
  }
}
