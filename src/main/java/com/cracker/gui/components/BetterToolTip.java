package com.cracker.gui.components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JToolTip;

import com.cracker.gui.AppWindow;

public interface BetterToolTip {

    ImageIcon getToolTipIcon();

    String getToolTipTitle();

    String getToolTipDescription();

    void setToolTipIcon(ImageIcon icon);

    void setToolTipTitle(String title);

    void setToolTipDescription(String description);

    @SuppressWarnings("serial")
	default JToolTip createImageToolTip(JComponent component) {

        JLabel iconLabel = new JLabel(getToolTipIcon());
        JLabel titleLabel = new JLabel(getToolTipTitle());
        JTextArea descriptionArea = new JTextArea(getToolTipDescription());
        
        titleLabel.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));
        descriptionArea.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));

        descriptionArea.setEditable(false);
        descriptionArea.setFocusable(false);
        descriptionArea.setOpaque(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setMargin(new Insets(0, 0, 0, 0));

        JPanel textPanel = new JPanel(new BorderLayout(0, 5));

        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descriptionArea, BorderLayout.CENTER);
        textPanel.setOpaque(false);

        JPanel contentPanel = new JPanel(new BorderLayout(15, 0));
        contentPanel.setOpaque(false);

        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        contentPanel.add(iconLabel, BorderLayout.WEST);

        contentPanel.add(textPanel, BorderLayout.CENTER);

        JToolTip toolTip = new JToolTip() {

        	@Override
        	public Dimension getPreferredSize() {

        	    final int minWidth = 0;
        	    final int maxWidth = 600;

        	    Insets insets = contentPanel.getInsets();

        	    int iconWidth = iconLabel.getPreferredSize().width + 15;

        	    FontMetrics metrics = descriptionArea.getFontMetrics(descriptionArea.getFont());

        	    int descriptionNaturalWidth = 0;

        	    String descriptionText = descriptionArea.getText();

        	    for (String line : descriptionText.split("\n", -1)) {
        	        descriptionNaturalWidth = Math.max(descriptionNaturalWidth, metrics.stringWidth(line));
        	    }
        	    
        	    int titleWidth = titleLabel.getPreferredSize().width;
        	    int textNaturalWidth = Math.max(descriptionNaturalWidth, titleWidth);
        	    int naturalWidth = insets.left + insets.right + iconWidth + textNaturalWidth;
        	    int width = Math.max(minWidth, Math.min(naturalWidth, maxWidth));
        	    int availableTextWidth = width - insets.left - insets.right - iconWidth;

        	    descriptionArea.setSize(availableTextWidth, Integer.MAX_VALUE);

        	    Dimension textPanelSize = textPanel.getPreferredSize();
        	    int iconHeight = iconLabel.getPreferredSize().height;
        	    int height = insets.top + insets.bottom + Math.max(textPanelSize.height, iconHeight);

        	    return new Dimension(width, height);
        	}
        };

        toolTip.setLayout(new BorderLayout());
        toolTip.add(contentPanel, BorderLayout.CENTER);

        return toolTip;
    }
}