package com.cracker.gui.info;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;

import com.cracker.gui.components.LeverCheckBox;
import com.cracker.gui.components.LinkLabel;
import com.cracker.translation.Language;
import com.cracker.translation.MessageKey;
import com.cracker.translation.Translations;

@SuppressWarnings("serial")
public class InfoPanel extends JPanel {
	
  private static final String TUTORIAL_LINK = "https://shattereddisk.github.io/rickroll/rickroll.mp4";
  private static final String REPOSITORY_LINK = "https://github.com/Estolit/BedrockCracker";
  
  private JLabel welcomeLabel = new JLabel();
  private LinkLabel tutorialLabel = new LinkLabel();
  private LinkLabel repositoryLabel = new LinkLabel();
  private JLabel creditsLabel = new JLabel();
  private LeverCheckBox darkMode = new LeverCheckBox();
  private LeverCheckBox devMode = new LeverCheckBox();
  
  private JComboBox<Language> languageBox = new JComboBox<Language>(Language.values());
  
  private Consumer<Boolean> devModeListener;
  private Consumer<Boolean> darkModeListener;

  public void setDevModeListener(Consumer<Boolean> listener) {
    devModeListener = listener;
  }
  
  public void setDarkModeListener(Consumer<Boolean> listener) {
	darkModeListener = listener;
  }

  /*
   * Information tab.
   *
   * It contains a welcome message, a YouTube link to the tutorial on the usage, a GitHub link to the public repository, a credit section with more links, a Dark Mode checkbox and a Developer Mode checkbox.
   * The Dark Mode will switch between light mode and dark mode from FlatLaf. It defaults to dark mode on start.
   * The Developer Mode will display a test button in both Settings and Cracker tabs that will automatically fill the inputs with randomly generated working values.
   */

  public InfoPanel() {
	
	tutorialLabel.setUrl(TUTORIAL_LINK);
	repositoryLabel.setUrl(REPOSITORY_LINK);

    final int PADDING = 10;

    setLayout(new BorderLayout());
    setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

    add(createInfoNorth(), BorderLayout.NORTH);
    add(createInfoSouth(), BorderLayout.SOUTH);

  }

  private JPanel createInfoNorth() {

    JPanel northPanel = new JPanel();
    northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

    northPanel.add(welcomeLabel);

    northPanel.add(Box.createVerticalStrut(8));

    northPanel.add(tutorialLabel);

    northPanel.add(Box.createVerticalStrut(4));

    northPanel.add(repositoryLabel);

    return northPanel;

  }

  private JPanel createInfoSouth() {

    JPanel southPanel = new JPanel();
    southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
    
    languageBox.setAlignmentX(JComboBox.LEFT_ALIGNMENT);
    languageBox.setMaximumSize(new Dimension(120, 30));
    languageBox.addActionListener(e -> {
    	Translations.INSTANCE.setLocale(((Language) languageBox.getSelectedItem()).locale());
    });
    southPanel.add(languageBox);
    
    southPanel.add(Box.createVerticalStrut(6));
    
    southPanel.add(darkMode);
    southPanel.add(devMode);
    
    southPanel.add(Box.createVerticalStrut(6));
    
    darkMode.setSelected(true);
    
    darkMode.addActionListener(e -> darkModeListener.accept(darkMode.isSelected()));
    devMode.addActionListener(e -> devModeListener.accept(devMode.isSelected()));

    addCredits(southPanel);

    return southPanel;
  }

  private void addCredits(JPanel panel) {

    panel.add(new JSeparator());

    panel.add(Box.createVerticalStrut(6));

    JLabel creditTitle = creditsLabel;
    creditTitle.setFont(creditTitle.getFont().deriveFont(Font.BOLD));
    panel.add(creditTitle);

    panel.add(Box.createVerticalStrut(6));

    String[][] creditList = {
        new String[]{"Estolit - Documentation and development", "https://github.com/Estolit/"},
        new String[]{"Kittycat7J - Logger and development", "https://github.com/Kittycat7J"},
        new String[]{"Matthew Bolan - LattiCG", "https://github.com/mjtb49"}
    };

    for (String[] pair : creditList) {
      LinkLabel linkLabel = new LinkLabel();
      linkLabel.setText(pair[0]);
      linkLabel.setUrl(pair[1]);
      panel.add(linkLabel);
      panel.add(Box.createVerticalStrut(4));
    }

  }
  
  public void updateTranslations() {
  	welcomeLabel.setText(Translations.INSTANCE.get(MessageKey.WELCOME));
  	tutorialLabel.setText(Translations.INSTANCE.get(MessageKey.TUTORIAL));
  	repositoryLabel.setText(Translations.INSTANCE.get(MessageKey.REPOSITORY));
  	creditsLabel.setText(Translations.INSTANCE.get(MessageKey.CREDITS));
  	darkMode.setText(Translations.INSTANCE.get(MessageKey.DARK_MODE));
  	devMode.setText(Translations.INSTANCE.get(MessageKey.DEV_MODE));
  	
  }
}
