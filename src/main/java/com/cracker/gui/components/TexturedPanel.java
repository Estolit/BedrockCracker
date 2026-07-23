package com.cracker.gui.components;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.TexturePaint;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public class TexturedPanel extends JPanel {

  private TexturePaint texture;

  public void paint(String path) {

    try {
      BufferedImage image = ImageIO.read(getClass().getResource(path));

      Rectangle r = new Rectangle(
          0, 0,
          image.getWidth(),
          image.getHeight()
      );

      texture = new TexturePaint(image, r);

      repaint();

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public TexturedPanel() {
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    if (texture != null) {
      Graphics2D g2 = (Graphics2D) g;
      g2.setPaint(texture);
      g2.fillRect(0, 0, getWidth(), getHeight());
    }
  }
}
