package com.cracker.gui.components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JToolTip;
import javax.swing.ToolTipManager;

import com.cracker.gui.AppWindow;

public interface BetterToolTip {

    ImageIcon getToolTipIcon();

    String getToolTipTitle();

    String getToolTipDescription();

    void setToolTipIcon(ImageIcon icon);

    void setToolTipTitle(String title);

    void setToolTipDescription(String description);

    /**
     * Call this in your implementing JComponent's constructor so tapping
     * on mobile/CheerpJ triggers the custom JToolTip immediately.
     */
    
    default void enableClickToolTip(JComponent component) {
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (component.getToolTipText() == null) {
                    return;
                }

                // Defer until after Swing's default mousePressed cancels existing tooltips
                javax.swing.SwingUtilities.invokeLater(() -> {
                    ToolTipManager manager = ToolTipManager.sharedInstance();
                    int originalDelay = manager.getInitialDelay();

                    manager.setInitialDelay(0);

                    // 1. Tell ToolTipManager the pointer entered the component (crucial for touch)
                    manager.mouseEntered(new MouseEvent(
                        component,
                        MouseEvent.MOUSE_ENTERED,
                        System.currentTimeMillis(),
                        0,
                        e.getX(),
                        e.getY(),
                        0,
                        false
                    ));

                    // 2. Trigger the tooltip immediately
                    manager.mouseMoved(new MouseEvent(
                        component,
                        MouseEvent.MOUSE_MOVED,
                        System.currentTimeMillis(),
                        0,
                        e.getX(),
                        e.getY(),
                        0,
                        false
                    ));

                    manager.setInitialDelay(originalDelay);
                });
            }
        });
    }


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
