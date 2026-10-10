package com.cracker;

import javax.swing.SwingUtilities;

import com.cracker.design.DesignStorage;
import com.cracker.exception.AppException;
import com.cracker.exception.ExceptionHandler;
import com.cracker.gui.AppWindow;
import com.cracker.profiles.ProfileStorage;

public class App {
	
  public static final String VERSION = "v1.0.0";

  public static void main(String[] args) {

    Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> ExceptionHandler.handle(throwable));
    
    try {
	    ProfileStorage.INSTANCE.init();
	    DesignStorage.INSTANCE.init();
	    
    } catch (AppException e) {
    	ExceptionHandler.handle(e);
    }
	  
    SwingUtilities.invokeLater(() -> new AppWindow().setVisible(true));
  }
}