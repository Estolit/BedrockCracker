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

import javax.swing.ImageIcon;
import javax.swing.JLabel;

import com.cracker.exception.AppException;
import com.cracker.exception.ExceptionHandler;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;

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
	    setToolTipText(url);

	    addMouseListener(new MouseAdapter() {
	      @Override
	      public void mouseClicked(MouseEvent event) {
	    	try {
	    	  openInBrowser(Translations.INSTANCE.get(OperationKey.OPEN_URL));
	    	  
	    	} catch (AppException e) {
	    	  ExceptionHandler.handle(e);
	    	}
	        
	      }
	    });
	  }
	  
	  public LinkLabel(String text, String url, String iconPath) {
		  
		  this();
		  
		  setText(text);
		  setUrl(url);
		  setIcon(new ImageIcon(getClass().getResource(iconPath)));
	  }
	  
	  public void setUrl(String url) {
		  this.url = url;
	  }

	  private void openInBrowser(String title) throws AppException {
		Desktop desktop = Desktop.getDesktop();
		
	    if (!Desktop.isDesktopSupported() || !desktop.isSupported(Desktop.Action.BROWSE)) {
	    	ErrorKey errorKey = copyToClipboard() ? ErrorKey.BROWSING_NOT_SUPPORTED : ErrorKey.CLIPBOARD_FAILED;
	    	
	    	throw new AppException(
	    			OperationKey.OPEN_URL,
	    			errorKey,
	    			url
	    		);
	    }
	    
	    URI uri;
	    
	    try {
	      uri = new URI(url);
	      
	    } catch (URISyntaxException e) {
	    	ErrorKey errorKey = copyToClipboard() ? ErrorKey.INVALID_URL_SYNTAX : ErrorKey.CLIPBOARD_FAILED;
	    	
	    	throw new AppException(
	    			OperationKey.OPEN_URL,
	    			errorKey,
	    			e,
	    			url
	    		);
	    }
	    
	    try {
	    	desktop.browse(uri);
	    	
	    } catch (IOException e) {	    	
	    	ErrorKey errorKey = copyToClipboard() ? ErrorKey.IO_ERROR : ErrorKey.CLIPBOARD_FAILED;
	    	
	    	throw new AppException(
	    			OperationKey.OPEN_URL,
	    			errorKey,
	    			e,
	    			url
	    		);
	    }
	  }

	  private boolean copyToClipboard() {
	    try {
	      Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(url), null);

	    } catch (IllegalStateException e) { //This stacktrace is lost, fix it TODO
	      return false;
	    }
	    return true;
	  }
}
