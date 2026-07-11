package com.cracker.gui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.TexturePaint;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.TitledBorder;

public class SwingUtil {
	
	@SuppressWarnings("serial")
	public static class TexturedPanel extends JPanel {
		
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
	    
	    public TexturedPanel() {}
	    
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
	
	@SuppressWarnings("serial")
	public static class TransparentPanel extends JPanel {
		
	    public TransparentPanel() {
	    	setOpaque(false);
	    }
	    
	    @Override
	    protected void paintComponent(Graphics g) {
	    	super.paintComponent(g);
	    }
	}
	
	@SuppressWarnings("serial")
	public static class LeverCheckBox extends JCheckBox {
		
	    public LeverCheckBox(String name) {
	    	
	    	super(name);
	    	
	        ImageIcon offIcon = new ImageIcon(getClass().getResource("/images/unlitlamp_icon.png"));
	        ImageIcon onIcon = new ImageIcon(getClass().getResource("/images/litlamp_icon.png"));
	        
	        setIcon(offIcon);
	        setSelectedIcon(onIcon);
	        
	        setBorderPainted(false);
	        setContentAreaFilled(false);
	        setFocusPainted(false);
	    }
	}
	
	@SuppressWarnings("serial")
	public static class IconTitledBorder extends TitledBorder {
		
	    private final ImageIcon icon;
	    
	    public IconTitledBorder(String title, ImageIcon icon) {
	        super(addSpacing(title, icon));
	        this.icon = icon;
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
	    	
	    	for (int space = 0; space < icon.getIconWidth(); space += 6) {
	    		offset += " ";
	    	}
	    	
	    	return offset + title;
	    }
	}
	
    /*
     * Scroll panel.
     * 
     * The method below will create and return a scroll pane from a given panel.
     */
    
    public static JScrollPane getScrollPane(JPanel panel) {
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        return scroll;
    }
    
    /*
     * Wrap panel.
     * 
     * This will put a given panel inside another one
     */
    
    public static JPanel wrapPanel(JPanel panel, int maxX, int maxY) {
    	JPanel wrapper = new JPanel();
    	wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));

        panel.setMaximumSize(new Dimension(maxX, maxY)); // your "max size"
        wrapper.add(panel);

        return wrapper;
    }
    
    /*
     * TODO
     */

    public static JLabel centeredLabel(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        return label;
    }

    public static JTextField createNumberField(int columns) {
        JTextField field = new JTextField(columns);
        field.setHorizontalAlignment(JTextField.CENTER);

        Dimension pref = field.getPreferredSize();
        field.setMaximumSize(new Dimension(pref.width*3, pref.height*4));

        field.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '-' && c != '\b') {
                    e.consume();
                }
            }
        });

        return field;
    }
    
    public static Font loadFont(String path) {
    	
    	Font font = null;

    	try {
			font = Font.createFont(Font.TRUETYPE_FONT, SwingUtil.class.getResourceAsStream(path));	
		} catch (FontFormatException | IOException e) {
			e.printStackTrace();
		}
    	
    	return font;
    }
}
