package com.cracker.gui.components;

import java.awt.Component;
import java.awt.Graphics;

import javax.swing.ImageIcon;
import javax.swing.border.TitledBorder;

import com.cracker.gui.AppWindow;

@SuppressWarnings("serial")
public class IconTitledBorder extends TitledBorder {

  private final ImageIcon icon;
  
  public IconTitledBorder(ImageIcon icon) {
	super("");
	this.icon = icon;
	setTitleFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));
  }
  
  @Override
  public void setTitle(String title) {
	  super.setTitle(addSpacing(title, icon));
  }

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {

    super.paintBorder(c, g, x, y, width, height);

    if (icon != null) {
      int iconX = x + 8;
      int iconY = y;

      icon.paintIcon(c, g, iconX, iconY);
    }
  }

  private static String addSpacing(String title, ImageIcon icon) {

    String offset = "";

    for (int space = 0; space < icon.getIconWidth(); space += 3) {
      offset += " ";
    }

    return offset + title;
  }
}
