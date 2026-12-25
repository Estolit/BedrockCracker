package com.cracker.gui.components;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToolTip;

@SuppressWarnings("serial")
public class InfoLabel extends JPanel implements BetterToolTip {

    private final DisplacedLabel label = new DisplacedLabel(0, 2.5f);
    private final InfoIcon infoIcon = new InfoIcon();
    
    private ImageIcon toolTipIcon;
    private String toolTipTitle;
    private String toolTipDescription;

    public InfoLabel() {

    	setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));

        add(label);
        add(Box.createHorizontalStrut(5));
        add(infoIcon);
    }
    
    private class DisplacedLabel extends JLabel {
    	
    	float xDisplacement;
    	float yDisplacement;
    	
    	private DisplacedLabel(float xDisplacement, float yDisplacement) {
    		this.xDisplacement = xDisplacement;
    		this.yDisplacement = yDisplacement;
    	}
    	
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(xDisplacement, yDisplacement);
            super.paintComponent(g2);
            g2.dispose();
        }
    }
    
    public void setText(String text) {
    	label.setText(text);
    }
    
    public void setFont(Font font) {
    	if (label != null) label.setFont(font);
    }

    @Override
    public void setToolTipIcon(ImageIcon icon) {
        this.toolTipIcon = icon;
        updateToolTip();
    }

    @Override
    public void setToolTipTitle(String title) {
        this.toolTipTitle = title;
        updateToolTip();
    }

    @Override
    public void setToolTipDescription(String description) {
        this.toolTipDescription = description;
        updateToolTip();
    }

    @Override
    public ImageIcon getToolTipIcon() {
        return toolTipIcon;
    }

    @Override
    public String getToolTipTitle() {
        return toolTipTitle;
    }

    @Override
    public String getToolTipDescription() {
        return toolTipDescription;
    }

    private void updateToolTip() {
        infoIcon.updateToolTip();
    }

    private class InfoIcon extends JLabel {

        private InfoIcon() {
            super(new ImageIcon(InfoLabel.class.getResource("/images/info_icon.png")));
            enableClickToolTip(this);
        }

        private void updateToolTip() {

            if (toolTipIcon != null || toolTipTitle != null || toolTipDescription != null) {
                setToolTipText(" ");

            } else {
                setToolTipText(null);
            }
        }

        @Override
        public JToolTip createToolTip() {
            return createImageToolTip(this);
        }
    }
}