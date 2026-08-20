package com.cracker;

import java.io.IOException;

import javax.swing.SwingUtilities;

import com.cracker.design.DesignStorage;
import com.cracker.gui.AppWindow;
import com.cracker.profiles.ProfileStorage;
import com.cracker.translation.Translations;

public class App {

  public static final ProfileStorage PROFILES = new ProfileStorage();
  public static final DesignStorage DESIGNS = new DesignStorage();
  
  public static final Translations TRANSLATIONS = new Translations();

  public static void main(String[] args) throws IOException {

    PROFILES.init();
    DESIGNS.init();
	  
    SwingUtilities.invokeLater(() -> new AppWindow().setVisible(true));
  }
}