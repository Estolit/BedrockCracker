package com.cracker.gui.info;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import com.cracker.App;
import com.cracker.gui.components.AnimatedCardPanel;
import com.cracker.gui.components.IconTitledBorder;
import com.cracker.gui.components.InfoLabel;
import com.cracker.gui.components.LeverCheckBox;
import com.cracker.gui.components.LinkLabel;
import com.cracker.translation.Language;
import com.cracker.translation.MessageKey;
import com.cracker.translation.Translations;
import com.formdev.flatlaf.FlatClientProperties;

@SuppressWarnings("serial")
public class InfoPanel extends JPanel {
	
  private static final String TUTORIAL_LINK = "https://youtube.com/playlist?list=PLNeNfH5AYn-M";
  private static final String REPOSITORY_LINK = "https://github.com/Estolit/BedrockCracker";
  
  private static final ImageIcon LOGO = new ImageIcon(InfoPanel.class.getResource("/images/logo.png"));
  
  private static final ImageIcon THEORY_ICON = new ImageIcon(InfoPanel.class.getResource("/images/book_animation.gif"));
  private static final ImageIcon TRANSLATION_ICON = new ImageIcon(InfoPanel.class.getResource("/images/translation_icon.png"));
  private static final ImageIcon SETUP_ICON = new ImageIcon(InfoPanel.class.getResource("/images/piston_icon.png"));
  private static final ImageIcon LIBRARY_ICON = new ImageIcon(InfoPanel.class.getResource("/images/library_icon.png"));
  
  private final IconTitledBorder researchCreditsBorder = new IconTitledBorder(THEORY_ICON);
  private final IconTitledBorder translationCreditsBorder = new IconTitledBorder(TRANSLATION_ICON);
  private final IconTitledBorder setupCreditsBorder = new IconTitledBorder(SETUP_ICON);
  private final IconTitledBorder libraryCreditsBorder = new IconTitledBorder(LIBRARY_ICON);
  
  private final AnimatedCardPanel cards = new AnimatedCardPanel();
  
  private final JLabel welcomeLabel = new JLabel();
  private final LinkLabel tutorialLabel = new LinkLabel();
  private final LinkLabel repositoryLabel = new LinkLabel();
  private final JLabel changelogLabel = new JLabel();
  private final JTextArea changelogAreaLabel = new JTextArea();
  private final JLabel creditsLabel = new JLabel();
  private final JLabel softwareByLabel = new JLabel();
  
  private final InfoLabel monkeysResearcherInfoLabel = new InfoLabel();
  private final InfoLabel pineAppleCakeResearcherInfoLabel = new InfoLabel();
  private final InfoLabel myrenResearcherInfoLabel = new InfoLabel();
  private final InfoLabel estolitDesignerInfoLabel = new InfoLabel();
  private final InfoLabel mxi10DesignerInfoLabel = new InfoLabel();
  private final InfoLabel kittycat7JDesignerInfoLabel = new InfoLabel();
  private final InfoLabel monkeysDesignerInfoLabel = new InfoLabel();
  private final InfoLabel lattiCGInfoLabel = new InfoLabel();
  private final InfoLabel jacksonInfoLabel = new InfoLabel();
  private final InfoLabel flatlafInfoLabel = new InfoLabel();
  
  private final LeverCheckBox darkMode = new LeverCheckBox();
  private final LeverCheckBox devMode = new LeverCheckBox();
  private final JComboBox<Language> languageBox = new JComboBox<Language>(Language.values());
  private final JButton previousButton = new JButton("<");
  private final JButton nextButton = new JButton(">");
  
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

    add(new TopPanel(), BorderLayout.NORTH);
    add(new CenterPanel(), BorderLayout.CENTER);
    add(new BottomPanel(), BorderLayout.SOUTH);

  }
  
  private class TopPanel extends JPanel {

	private TopPanel() {
	  
	  setLayout(new BorderLayout());
	  
	  add(createInfoNorth(), BorderLayout.WEST);
	  add(new PreferencesPanel(), BorderLayout.EAST);
	  add(new JSeparator(), BorderLayout.SOUTH);
	}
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
  
  private class PreferencesPanel extends JPanel {

	private PreferencesPanel() {

	  setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	  
	  for (Language lang : Language.values()) {
		  if (lang.locale().getLanguage().equals(Translations.INSTANCE.getLocale().getLanguage())) {
			  languageBox.setSelectedItem(lang);
			  break;
		  }
	  }

	  languageBox.setMaximumSize(new Dimension(120, 30));
	  languageBox.addActionListener(e -> {
	    Translations.INSTANCE.setLocale(((Language) languageBox.getSelectedItem()).locale());
	  });
	  
	  darkMode.addActionListener(e -> darkModeListener.accept(darkMode.isSelected()));
	  darkMode.setSelected(true);
	  
	  devMode.addActionListener(e -> devModeListener.accept(devMode.isSelected()));
	  devMode.setSelected(false);
	  
	  languageBox.setAlignmentX(JComboBox.RIGHT_ALIGNMENT);
	  darkMode.setAlignmentX(LeverCheckBox.RIGHT_ALIGNMENT);
	  devMode.setAlignmentX(LeverCheckBox.RIGHT_ALIGNMENT);
	  darkMode.setHorizontalTextPosition(SwingConstants.LEFT);
	  devMode.setHorizontalTextPosition(SwingConstants.LEFT);
	  
	  add(languageBox);
	  add(Box.createVerticalStrut(6));
	  add(darkMode);
	  add(devMode);
	  add(Box.createVerticalStrut(6));
	}
  }
  
  private class CenterPanel extends JPanel {
		
	private CenterPanel() {
		
      setLayout(new BorderLayout());

	  cards.addCard(new InfoCard());
	  cards.addCard(new CreditsCard());

	  previousButton.addActionListener(e -> previousCard());
	  nextButton.addActionListener(e -> nextCard());

	  add(cards, BorderLayout.CENTER);
	  
	  refreshButtons();
	}
	
	private void nextCard() {
	  cards.next();
	  refreshButtons();
	}
	
	private void previousCard() {
	  cards.previous();
	  refreshButtons();
	}
	
	private void refreshButtons() {
	  nextButton.setEnabled(cards.getCurrentIndex() < cards.getTotalCards() - 1);
	  previousButton.setEnabled(cards.getCurrentIndex() > 0);
	}
  }
  
  private class InfoCard extends JPanel {
	
    private static final int PADDING_X = 5;
    private static final int PADDING_Y = 10;
	
	private InfoCard() {
	  
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(PADDING_Y, PADDING_X, PADDING_Y, PADDING_X));

        changelogAreaLabel.setEditable(false);
        changelogAreaLabel.setFocusable(false);
        changelogAreaLabel.setLineWrap(true);
        changelogAreaLabel.setWrapStyleWord(true);
        changelogAreaLabel.setMargin(new Insets(0, 0, 0, 0));
        changelogAreaLabel.setBorder(BorderFactory.createEmptyBorder(PADDING_Y, 0, 0, 0));
        
        JLabel versionLabel = new JLabel();
        versionLabel.setText(App.VERSION);
        versionLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground;");

        JPanel contentPanel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.add(changelogLabel, BorderLayout.NORTH);
        headerPanel.add(new JSeparator(), BorderLayout.SOUTH);

        JPanel footerPanel = new JPanel(new BorderLayout());

        footerPanel.add(versionLabel, BorderLayout.SOUTH);

        contentPanel.add(headerPanel, BorderLayout.NORTH);
        contentPanel.add(changelogAreaLabel, BorderLayout.CENTER);
        contentPanel.add(footerPanel, BorderLayout.SOUTH);

        add(contentPanel, BorderLayout.CENTER);
        add(new JLabel(LOGO), BorderLayout.EAST);
	}
  }
  
  private class CreditsCard extends JPanel {
	  
	private static final int GRID_ROWS = 1;
	private static final int DYNAMIC_COLUMNS = 0;
	
	private static final int GAP_X = 5;
	private static final int GAP_Y = 5;
	
	private static final int INNER_PADDING = 5;
	private static final int OUTER_PADDING = 10;
	
	private static final int MAX_LABEL_WIDTH = 140;
	private static final int MAX_LABEL_HEIGHT = 24;
	
	private static final int MAX_TEXT_WIDTH = 120;
	
	private CreditsCard() {
	
      setLayout(new BorderLayout());
      setBorder(BorderFactory.createEmptyBorder(OUTER_PADDING, GAP_X, OUTER_PADDING, GAP_X));

      JPanel headerPanel = new JPanel(new BorderLayout());
      headerPanel.add(creditsLabel, BorderLayout.NORTH);
      headerPanel.add(new JSeparator(), BorderLayout.SOUTH);
	  
	  JPanel creditsGrid = new JPanel(new GridLayout(GRID_ROWS, DYNAMIC_COLUMNS, GAP_X, GAP_Y));
	  creditsGrid.setBorder(BorderFactory.createEmptyBorder(OUTER_PADDING, 0, 0, 0));
	  
	  JPanel researchCredits = new JPanel();
	  JPanel translationCredits = new JPanel();
	  JPanel setupCredits = new JPanel();
	  JPanel libraryCredits = new JPanel();
	  
	  researchCredits.setLayout(new FlowLayout());
	  translationCredits.setLayout(new FlowLayout());
	  setupCredits.setLayout(new FlowLayout());
	  libraryCredits.setLayout(new FlowLayout());
	  
	  researchCredits.setBorder(BorderFactory.createCompoundBorder(researchCreditsBorder, BorderFactory.createEmptyBorder(INNER_PADDING, INNER_PADDING, INNER_PADDING, INNER_PADDING)));
	  translationCredits.setBorder(BorderFactory.createCompoundBorder(translationCreditsBorder, BorderFactory.createEmptyBorder(INNER_PADDING, INNER_PADDING, INNER_PADDING, INNER_PADDING)));
	  setupCredits.setBorder(BorderFactory.createCompoundBorder(setupCreditsBorder, BorderFactory.createEmptyBorder(INNER_PADDING, INNER_PADDING, INNER_PADDING, INNER_PADDING)));
	  libraryCredits.setBorder(BorderFactory.createCompoundBorder(libraryCreditsBorder, BorderFactory.createEmptyBorder(INNER_PADDING, INNER_PADDING, INNER_PADDING, INNER_PADDING)));
	  
	  // research credits
	  
	  JPanel monkeysResearcherPanel = new JPanel(new BorderLayout());
	  JPanel pineAppleCakeResearcherPanel = new JPanel(new BorderLayout());
	  JPanel myrenResearcherPanel = new JPanel(new BorderLayout());
	  
	  monkeysResearcherPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  pineAppleCakeResearcherPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  myrenResearcherPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  
	  LinkLabel monkeysResearcherLabel = new LinkLabel("Monkeys", "https://discord.gg/3hCX7rrWTq", "/images/monkeys_icon.png");
	  LinkLabel pineAppleCakeResearcherLabel = new LinkLabel("@PineAppleCake", "https://github.com/Pineapplecake", "/images/chibi-Pine_Apple_Cake.png");
	  LinkLabel myrenResearcherLabel = new LinkLabel("@Myren", "https://www.youtube.com/@myreneario7216", "/images/chibi-Myren.png");
	  
	  pineAppleCakeResearcherLabel.setPreferredSize(new Dimension(MAX_TEXT_WIDTH, MAX_LABEL_HEIGHT));
	  
	  monkeysResearcherPanel.add(monkeysResearcherLabel, BorderLayout.WEST);
	  monkeysResearcherPanel.add(monkeysResearcherInfoLabel, BorderLayout.EAST);
	  
	  pineAppleCakeResearcherPanel.add(pineAppleCakeResearcherLabel, BorderLayout.WEST);
	  pineAppleCakeResearcherPanel.add(pineAppleCakeResearcherInfoLabel, BorderLayout.EAST);
	  
	  myrenResearcherPanel.add(myrenResearcherLabel, BorderLayout.WEST);
	  myrenResearcherPanel.add(myrenResearcherInfoLabel, BorderLayout.EAST);
	  
	  researchCredits.add(monkeysResearcherPanel);
	  researchCredits.add(pineAppleCakeResearcherPanel);
	  //researchCredits.add(myrenResearcherPanel);
	  
	  // translation credits
	  
	  JPanel estolitTranslatorPanel = new JPanel(new BorderLayout());
	  JPanel kittycat7JTranslatorPanel = new JPanel(new BorderLayout());
	  JPanel elCommandMCTranslatorPanel = new JPanel(new BorderLayout());
	  
	  estolitTranslatorPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  kittycat7JTranslatorPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  elCommandMCTranslatorPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  
	  LinkLabel estolitTranslatorLabel = new LinkLabel("@Estolit", "https://github.com/Estolit", "/images/chibi-Estolit.png");
	  LinkLabel kittycat7JTranslatorLabel = new LinkLabel("@Kittycat7J", "https://github.com/Kittycat7J", "/images/chibi-Kittycat7J.png");
	  LinkLabel elCommandMCTranslatorLabel = new LinkLabel("@Command", "https://www.youtube.com/@sayCommand", "/images/chibi-ElCommandMC.png");
	  
	  estolitTranslatorPanel.add(estolitTranslatorLabel, BorderLayout.WEST);
	  estolitTranslatorPanel.add(new JLabel(new ImageIcon(getClass().getResource("/images/spain_flag.png"))), BorderLayout.CENTER);
	  estolitTranslatorPanel.add(new JLabel(new ImageIcon(getClass().getResource("/images/uk_flag.png"))), BorderLayout.EAST);
	  
	  kittycat7JTranslatorPanel.add(kittycat7JTranslatorLabel, BorderLayout.WEST);
	  kittycat7JTranslatorPanel.add(new JLabel(new ImageIcon(getClass().getResource("/images/uk_flag.png"))), BorderLayout.EAST);
	  
	  elCommandMCTranslatorPanel.add(elCommandMCTranslatorLabel, BorderLayout.WEST);
	  elCommandMCTranslatorPanel.add(new JLabel(new ImageIcon(getClass().getResource("/images/romania_flag.png"))), BorderLayout.EAST);
	  
	  elCommandMCTranslatorLabel.setPreferredSize(new Dimension(MAX_TEXT_WIDTH, MAX_LABEL_HEIGHT));
	  
	  translationCredits.add(estolitTranslatorPanel);
	  translationCredits.add(kittycat7JTranslatorPanel);
	  translationCredits.add(elCommandMCTranslatorPanel);
	  
	  // setup credits
	  
	  JPanel estolitDesignerPanel = new JPanel(new BorderLayout());
	  JPanel mxi10DesignerPanel = new JPanel(new BorderLayout());
	  JPanel kittycat7JDesignerPanel = new JPanel(new BorderLayout());
	  JPanel monkeysDesignerPanel = new JPanel(new BorderLayout());
	  
	  estolitDesignerPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  mxi10DesignerPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  kittycat7JDesignerPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  monkeysDesignerPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  
	  LinkLabel estolitDesignerLabel = new LinkLabel("@Estolit", "https://github.com/Estolit", "/images/chibi-Estolit.png");
	  LinkLabel mxi10DesignerLabel = new LinkLabel("@Mxi10", "https://www.youtube.com/@thecraftingfederation2425", "/images/chibi-Mxi10.png");
	  LinkLabel kittycat7JDesignerLabel = new LinkLabel("@Kittycat7J", "https://github.com/Kittycat7J", "/images/chibi-Kittycat7J.png");
	  LinkLabel monkeysDesignerLabel = new LinkLabel("Monkeys", "https://discord.gg/3hCX7rrWTq", "/images/monkeys_icon.png");
	  
	  estolitDesignerPanel.add(estolitDesignerLabel, BorderLayout.WEST);
	  estolitDesignerPanel.add(estolitDesignerInfoLabel, BorderLayout.EAST);
	  
	  mxi10DesignerPanel.add(mxi10DesignerLabel, BorderLayout.WEST);
	  mxi10DesignerPanel.add(mxi10DesignerInfoLabel, BorderLayout.EAST);
	  
	  kittycat7JDesignerPanel.add(kittycat7JDesignerLabel, BorderLayout.WEST);
	  kittycat7JDesignerPanel.add(kittycat7JDesignerInfoLabel, BorderLayout.EAST);
	  
	  monkeysDesignerPanel.add(monkeysDesignerLabel, BorderLayout.WEST);
	  monkeysDesignerPanel.add(monkeysDesignerInfoLabel, BorderLayout.EAST);
	  
	  setupCredits.add(estolitDesignerPanel);
	  setupCredits.add(mxi10DesignerPanel);
	  //setupCredits.add(kittycat7JDesignerPanel);
	  setupCredits.add(monkeysDesignerPanel);
	  
	  // libraries credits
	  
	  JPanel lattiCGPanel = new JPanel(new BorderLayout());
	  JPanel jacksonPanel = new JPanel(new BorderLayout());
	  JPanel flatlafPanel = new JPanel(new BorderLayout());
	  
	  lattiCGPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  jacksonPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  flatlafPanel.setPreferredSize(new Dimension(MAX_LABEL_WIDTH, MAX_LABEL_HEIGHT));
	  
	  LinkLabel lattiCGLabel = new LinkLabel("LattiCG", "https://github.com/mjtb49/LattiCG", "/images/chibi-SicksonFSJoe.png");
	  LinkLabel jacksonLabel = new LinkLabel("Jackson", "https://github.com/FasterXML/jackson", "/images/fasterxml_icon.png");
	  LinkLabel flatlafLabel = new LinkLabel("FlatLaf", "https://github.com/JFormDesigner/FlatLaf", "/images/jformdesigner_icon.png");
	  
	  lattiCGPanel.add(lattiCGLabel, BorderLayout.WEST);
	  lattiCGPanel.add(lattiCGInfoLabel, BorderLayout.EAST);

	  jacksonPanel.add(jacksonLabel, BorderLayout.WEST);
	  jacksonPanel.add(jacksonInfoLabel, BorderLayout.EAST);

	  flatlafPanel.add(flatlafLabel, BorderLayout.WEST);
	  flatlafPanel.add(flatlafInfoLabel, BorderLayout.EAST);
	  
	  libraryCredits.add(lattiCGPanel);
	  libraryCredits.add(jacksonPanel);
	  libraryCredits.add(flatlafPanel);
	  
	  creditsGrid.add(researchCredits);
	  creditsGrid.add(translationCredits);
	  creditsGrid.add(setupCredits);
	  creditsGrid.add(libraryCredits);
	  
      add(headerPanel, BorderLayout.NORTH);
      add(creditsGrid, BorderLayout.CENTER);
	}
  }
  
  private class BottomPanel extends JPanel {

	private BottomPanel() {

	  setLayout(new BorderLayout());

	  add(new JSeparator(), BorderLayout.NORTH);
	  add(new CreditsPanel(), BorderLayout.WEST);
	  
	  JPanel navigation = new JPanel();
	  navigation.add(previousButton);
	  navigation.add(nextButton);
	  add(navigation, BorderLayout.EAST);
	}
  }

  private class CreditsPanel extends JPanel {

	private CreditsPanel() {
		
	  setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

	  LinkLabel estolitLabel = new LinkLabel("@Estolit", "https://github.com/Estolit", "/images/chibi-Estolit.png");
	  LinkLabel kittycat7JLabel = new LinkLabel("@Kittycat7J", "https://github.com/Kittycat7J", "/images/chibi-Kittycat7J.png");
	  
	  add(Box.createVerticalStrut(5));
	  add(softwareByLabel);
	  add(Box.createVerticalStrut(2));
	  add(estolitLabel);
	  add(Box.createVerticalStrut(5));
	  add(kittycat7JLabel);
	}
  }
  
  public void updateTranslations() {
  	welcomeLabel.setText(Translations.INSTANCE.get(MessageKey.WELCOME));
  	tutorialLabel.setText(Translations.INSTANCE.get(MessageKey.TUTORIAL));
  	repositoryLabel.setText(Translations.INSTANCE.get(MessageKey.REPOSITORY));
  	creditsLabel.setText(Translations.INSTANCE.get(MessageKey.CREDITS));
  	darkMode.setText(Translations.INSTANCE.get(MessageKey.DARK_MODE));
  	devMode.setText(Translations.INSTANCE.get(MessageKey.DEV_MODE));
  	softwareByLabel.setText(Translations.INSTANCE.get(MessageKey.BY));
  	
    changelogLabel.setText(Translations.INSTANCE.get(MessageKey.CHANGELOG));
    changelogAreaLabel.setText(Translations.INSTANCE.get(MessageKey.CHANGES));
    
    monkeysResearcherInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.RESEARCH_MONKEYS));
    monkeysResearcherInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.RESEARCH_MONKEYS.tooltipKey()));
    pineAppleCakeResearcherInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.RESEARCH_PINEAPPLECAKE));
    pineAppleCakeResearcherInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.RESEARCH_PINEAPPLECAKE.tooltipKey()));
    myrenResearcherInfoLabel.setToolTipTitle(null);
    myrenResearcherInfoLabel.setToolTipDescription(null);
    estolitDesignerInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.SETUP_ESTOLIT));
    estolitDesignerInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.SETUP_ESTOLIT.tooltipKey()));
    mxi10DesignerInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.SETUP_MXI10));
    mxi10DesignerInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.SETUP_MXI10.tooltipKey()));
    kittycat7JDesignerInfoLabel.setToolTipTitle(null);
    kittycat7JDesignerInfoLabel.setToolTipDescription(null);
    monkeysDesignerInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.SETUP_MONKEYS));
    monkeysDesignerInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.SETUP_MONKEYS.tooltipKey()));
    lattiCGInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.LIBRARY_LATTICG));
    lattiCGInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.LIBRARY_LATTICG.tooltipKey()));
    jacksonInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.LIBRARY_JACKSON));
    jacksonInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.LIBRARY_JACKSON.tooltipKey()));
    flatlafInfoLabel.setToolTipTitle(Translations.INSTANCE.get(MessageKey.LIBRARY_FLATLAF));
    flatlafInfoLabel.setToolTipDescription(Translations.INSTANCE.get(MessageKey.LIBRARY_FLATLAF.tooltipKey()));
  	
    researchCreditsBorder.setTitle(Translations.INSTANCE.get(MessageKey.RESEARCH));
    translationCreditsBorder.setTitle(Translations.INSTANCE.get(MessageKey.TRANSLATIONS));
    setupCreditsBorder.setTitle(Translations.INSTANCE.get(MessageKey.SETUPS));
    libraryCreditsBorder.setTitle(Translations.INSTANCE.get(MessageKey.LIBRARIES));
  }
}
