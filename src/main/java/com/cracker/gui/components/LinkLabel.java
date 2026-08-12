package com.cracker.gui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

@SuppressWarnings("serial")
public class LinkLabel extends JLabel {
	
	  /*
	   * External links.
	   *
	   * The following methods manage external links.
	   * The first one creates blue labels containing the desired display text, associated to a URL.
	   * The second method is called whenever the user clicks on the label, it will try opening the URL on the default web browser.
	   * The third method will offer alternative ways of accessing the URL if the web browser doesn't open.
	   */
	
	  private String url;

	  public LinkLabel() {
		  
	    super();
	    
	    setForeground(Color.CYAN.darker());
	    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

	    addMouseListener(new MouseAdapter() {
	      @Override
	      public void mouseClicked(MouseEvent e) {
	        openInBrowser(url, "Open Link");
	      }
	    });
	  }
	  
	  public void setUrl(String url) {
		  this.url = url;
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
	          null,
	          reason + "\nThe URL was copied to your clipboard:\n" + url,
	          title,
	          JOptionPane.INFORMATION_MESSAGE
	      );
	    } catch (IllegalStateException ex) {
	      JOptionPane.showMessageDialog(
	          null,
	          reason + "\nPlease open this URL manually:\n" + url,
	          title,
	          JOptionPane.INFORMATION_MESSAGE
	      );
	    }
	  }
}
