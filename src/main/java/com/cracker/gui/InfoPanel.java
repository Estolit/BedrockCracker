package com.cracker.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;

import com.cracker.gui.SwingUtil.LeverCheckBox;

@SuppressWarnings("serial")
public class InfoPanel extends JPanel {
	
	AppWindow mainWindow;
	
	private LeverCheckBox darkMode;
	public boolean isDarkMode() { return darkMode.isSelected(); }
	
	private LeverCheckBox devMode;
    public boolean isDevMode() { return devMode.isSelected(); }
    public void addDevListener(ActionListener listener) { devMode.addActionListener(listener); }
    
    /* 
     * Information tab.
     * 
     * It contains a welcome message, a YouTube link to the tutorial on the usage, a GitHub link to the public repository, a credit section with more links, a Dark Mode checkbox and a Developer Mode checkbox.
     * The Dark Mode will switch between light mode and dark mode from FlatLaf. It defaults to dark mode on start.
     * The Developer Mode will display a test button in both Settings and Cracker tabs that will automatically fill the inputs with randomly generated working values.
     */
	
	public InfoPanel(AppWindow mw) {
		
		mainWindow = mw;
		
		final int PADDING = 10;
		
	    setLayout(new BorderLayout());
	    setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

	    add(createInfoNorth(), BorderLayout.NORTH);
	    add(createInfoSouth(), BorderLayout.SOUTH);
		
	}
    
    private JPanel createInfoNorth() {
    	
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

        northPanel.add(new JLabel("Welcome!"));
        
        northPanel.add(Box.createVerticalStrut(8));

        northPanel.add(createLinkLabel(
                "In depth tutorial",
                "https://shattereddisk.github.io/rickroll/rickroll.mp4"
        ));

        northPanel.add(Box.createVerticalStrut(4));

        northPanel.add(createLinkLabel(
                "GitHub repository",
                "https://github.com/Estolit/BedrockCracker"
        ));
        
        return northPanel;
        
    }
    
    private JPanel createInfoSouth() {

        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        
        darkMode = new LeverCheckBox("Dark Mode");
        darkMode.setSelected(true);
        southPanel.add(darkMode);
        darkMode.addActionListener(e -> { mainWindow.toggleDarkMode(darkMode.isSelected()); });
        
        devMode = new LeverCheckBox("Developer Mode");
        southPanel.add(devMode);
        southPanel.add(Box.createVerticalStrut(6));
        
        addCredits(southPanel);
        
        return southPanel;
    }
    
    private void addCredits(JPanel panel) {
    	
        panel.add(new JSeparator());
        
        panel.add(Box.createVerticalStrut(6));

        JLabel creditTitle = new JLabel("Credits");
        creditTitle.setFont(creditTitle.getFont().deriveFont(Font.BOLD));
        panel.add(creditTitle);

        panel.add(Box.createVerticalStrut(6));
        
        String[][] creditList = {
			    new String[]{"Estolit - Documentation and development", "https://github.com/Estolit/"},
			    new String[]{"Kittycat7J - Logger and development", "https://github.com/Kittycat7J"},
			    new String[]{"Matthew Bolan - LattiCG", "https://github.com/mjtb49"}
        };

        for (String[] pair : creditList) {
        	panel.add(createLinkLabel(pair[0], pair[1]));
        	panel.add(Box.createVerticalStrut(4));
        }

    }
    
    /*
     * External links.
     * 
     * The following methods manage external links.
     * The first one creates blue labels containing the desired display text, associated to a URL.
     * The second method is called whenever the user clicks on the label, it will try opening the URL on the default web browser.
     * The third method will offer alternative ways of accessing the URL if the web browser doesn't open.
     */
    
    private JLabel createLinkLabel(String text, String url) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.CYAN.darker());
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openInBrowser(url, "Open Link");

            }
        });

        return label;
    }

    private void openInBrowser(String url, String title) {
        if (!Desktop.isDesktopSupported()) {
            showOpenFallback(title, "Desktop browsing is not supported on this system.", url);
            return;
        }
        Desktop desktop = Desktop.getDesktop();
        if (!desktop.isSupported(Desktop.Action.BROWSE)) {
            showOpenFallback(title, "Desktop browsing is not supported on this system.", url);
            return;
        }
        try {
            desktop.browse(new URI(url));
        } catch (IOException | URISyntaxException | UnsupportedOperationException ex) {
            showOpenFallback(title, "Failed to open the link.", url);
        }
    }

    private void showOpenFallback(String title, String reason, String url) {
        try {
            Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(new StringSelection(url), null);
            JOptionPane.showMessageDialog(
            	SwingUtilities.getWindowAncestor(this),
                reason + "\nThe URL was copied to your clipboard:\n" + url,
                title,
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
            	SwingUtilities.getWindowAncestor(this),
                reason + "\nPlease open this URL manually:\n" + url,
                title,
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
