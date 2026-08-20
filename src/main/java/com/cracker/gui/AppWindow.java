package com.cracker.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;

import com.cracker.manipulation.Reversal;
import com.cracker.manipulation.Simulation;
import com.cracker.settings.Settings;
import com.cracker.App;
import com.cracker.design.Design;
import com.cracker.gui.components.TexturedPanel;
import com.cracker.gui.components.TransparentPanel;
import com.cracker.gui.info.InfoPanel;
import com.cracker.gui.reversal.ReversalPanel;
import com.cracker.gui.settings.SettingsPanel;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

@SuppressWarnings("serial")
public class AppWindow  extends JFrame {
	
	private static final String FRAME_NAME = "Bedrock Item RNG"; // TODO (Maybe change the name)
	
	private static final int MIN_FRAME_WIDTH = 390;
	private static final int MIN_FRAME_HEIGHT = 310;
	
	private static final int DEFAULT_FRAME_WIDTH = 690;
	private static final int DEFAULT_FRAME_HEIGHT = 700;
	
	public static final float BASE_FONT_SIZE = 12f;
	public static final Font MINECRAFT_FONT = loadFont("/fonts/Minecraftia-Regular-Fixed.ttf");
	public static final Font MINECRAFT_FONT_BOLD = loadFont("/fonts/MinecraftBold-nMK1.otf");
	
	private static final List<String> ACTIVE_ICONS = List.of(
			"/images/oxeyedaisy_animation.gif",
			"/images/gear_animation.gif",
			"/images/hopper_animation.gif"
		);

	private static final List<String> INACTIVE_ICONS = List.of(
			"/images/oxeyedaisy_icon.png",
			"/images/gear_icon.png",
			"/images/hopper_icon.png"
		);
	
	private static final int PADDING = 8;
	
	private JTabbedPane tabs;
	
	private TexturedPanel backgroundPanel;
	
	private InfoPanel infoPanel = new InfoPanel();
	private SettingsPanel settingsPanel = new SettingsPanel();
	private ReversalPanel reversalPanel;

	private JLabel statusLabel;
	
    public void setStatus(String text) {
    	statusLabel.setText(text);
    }
    
    /*
     * Frame creation and initialization.
     * 
     * This method starts the program by creating a frame. The frame is set a name and a bedrock block icon.
     * A tabbed panel is created and later added to the frame. Three tabs are added: Info, Settings, and Reversal.
     * At the bottom, the frame contains a label that will display information about the state and outputs of different processes in the program. It's blank on start.
     * Dark mode is enabled by default.
     */
    
    public AppWindow() {
    	
    	setName(FRAME_NAME);
    	setIconImage((new ImageIcon(AppWindow.class.getResource("/images/bedrock_icon.png")).getImage()));
    	setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    	
        setSize(DEFAULT_FRAME_WIDTH, DEFAULT_FRAME_HEIGHT);
        setMinimumSize(new Dimension(MIN_FRAME_WIDTH, MIN_FRAME_HEIGHT));
        setLocationRelativeTo(null);
        
        FlatLightLaf.setup();
        FlatDarkLaf.setup();
    	ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
    	
    	reversalPanel = new ReversalPanel();
    	
    	App.TRANSLATIONS.setTranslationListener(this::updateTranslations);
        infoPanel.setDarkModeListener(this::toggleDarkMode);
        infoPanel.setDevModeListener(reversalPanel::setDevMode);
        settingsPanel.setRunListener(this::runClicked);
        settingsPanel.setStatusListener(this::setStatus);
        reversalPanel.setStatusListener(this::setStatus);
        reversalPanel.setRunListener(this::runClicked);
        
        tabs = new JTabbedPane();
        
        tabs.addTab(App.TRANSLATIONS.get("tab.info"), infoPanel);
        tabs.addTab(App.TRANSLATIONS.get("tab.settings"), settingsPanel);
        tabs.addTab(App.TRANSLATIONS.get("tab.reversal"), reversalPanel);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        statusLabel.setOpaque(true);
        
        TransparentPanel mainPanel = new TransparentPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(tabs, BorderLayout.CENTER);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setMaximumSize(new Dimension(1000, 1000));
        
    	backgroundPanel = new TexturedPanel();
    	backgroundPanel.setLayout(new BoxLayout(backgroundPanel, BoxLayout.Y_AXIS));
        backgroundPanel.add(mainPanel);

        setContentPane(backgroundPanel);
        
        tabs.addChangeListener(e -> updateIcons());
        
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) { 
                updateFontSizes();
            }
        });
        
        toggleDarkMode(true);
    	updateTranslations();
        updateIcons();
    }
    
    /*
     * Dark Mode
     * 
     * This method simply toggles dark mode. 
     * It selects either FlatDarkLaf or FlatLightLaft, and paints the background panel either with a dark bedrock texture or a light one.
     */
    
    public void toggleDarkMode(boolean dark) {
    	
        try {
        	
            UIManager.setLookAndFeel(dark ? new FlatDarkLaf() : new FlatLightLaf());
            SwingUtilities.updateComponentTreeUI(this);
            
            String path = (dark) ? "/images/tile_dark.png" : "/images/tile_light.png";
        	backgroundPanel.paint(path);
            

        } catch (Exception e) {
        	
            e.printStackTrace();
        }
    }
    
    public void updateTranslations() {
        infoPanel.updateTranslations();
        settingsPanel.updateTranslations();
        reversalPanel.updateTranslations();

        tabs.setTitleAt(tabs.indexOfComponent(infoPanel), App.TRANSLATIONS.get("tab.info"));
        tabs.setTitleAt(tabs.indexOfComponent(settingsPanel), App.TRANSLATIONS.get("tab.settings"));
        tabs.setTitleAt(tabs.indexOfComponent(reversalPanel), App.TRANSLATIONS.get("tab.reversal"));
    }
    
    /*
     * Dynamic icons.
     * 
     * blablabla TODO (The commenting)
     * 
     */
    
    private void updateIcons() {
    	
        int selectedTab = tabs.getSelectedIndex();

        for (int tab = 0; tab < tabs.getTabCount(); tab++) {
        	
        	tabs.setIconAt(tab, new ImageIcon(getClass().getResource(tab == selectedTab ? ACTIVE_ICONS.get(tab) : INACTIVE_ICONS.get(tab))));
        }
    }
    
    /*
     * Dynamic font size.
     * 
     * This method will scale the font accordingly to the window size. The method below applies the change recursively along every container.
     */
    
    public static Font loadFont(String path) {

        Font font = null;

        try {
          font = Font.createFont(Font.TRUETYPE_FONT, AppWindow.class.getResourceAsStream(path));
        } catch (FontFormatException | IOException e) {
          e.printStackTrace();
        }

        return font;
    }
    
    private void updateFontSizes() {
    	
        int width = this.getWidth();
        int height = this.getHeight();
        float base = Math.min(width, height) / 600f;
        float scaleFactor = Math.max(0.75f, Math.min(1.10f, base));
        float newFontSize = BASE_FONT_SIZE * scaleFactor;
        
        updateComponentFonts(this, newFontSize);
    }
    
    private void updateComponentFonts(java.awt.Component component, float fontSize) {
        if (component instanceof javax.swing.JComponent) {
        	
            component.setFont(MINECRAFT_FONT.deriveFont(fontSize));
        }
        
        if (component instanceof java.awt.Container) {
            for (java.awt.Component child : ((java.awt.Container) component).getComponents()) {
                updateComponentFonts(child, fontSize);
            }
        }
    }
    
	/*
	 * Run action.
	 * 
     * The following method is called once the user clicks on the "Run" button.
     * Settings are read from the settings tab and hopper readings from the reversal one.
     * If the requirements are met, the program will first try to reverse the seed from the readings, then make an attempt on that reversed seed.
     * Finally, if both succeed, the steps the user needs to make in Minecraft are displayed.
	 */

    public void runClicked() {
    	
	    try {
	    	
        	Settings settings = settingsPanel.generateSettings();
	        List<Integer> readings = reversalPanel.generateReadings();
	        
            checkRestrictions(settings);
	        
	        Reversal reversal = new Reversal(readings);
	        reversal.reverseSeed();
	        
	        Design design = App.DESIGNS.getDesign(settings.designSettings().designName()).orElse(null);
            
        	Simulation sim = new Simulation(settings, reversal.getReversedSeed(), design);
        	sim.simulate();
        	
        	statusLabel.setText("Target Seed: " + sim.getTargetSeed());
            
            displaySteps(sim);
	        
	    } catch (NumberFormatException e) {
	    	
	    	statusLabel.setText("Incorrect number format.");
	    	
	        JOptionPane.showMessageDialog(
		            this,
		            "Please enter valid numbers in all enabled fields.",
		            "Invalid Input",
		            JOptionPane.ERROR_MESSAGE
	        );
	        
	    } catch (IllegalArgumentException e) {
	    	
	    	statusLabel.setText("Incorrect information provided.");	
	    	
	        JOptionPane.showMessageDialog(
		            this,
		            e.getMessage(),
		            "Invalid Input",
		            JOptionPane.ERROR_MESSAGE
	        );
	        
	    } catch (IOException e) {
	    	
	    	statusLabel.setText(e.getMessage());	
	    	
	        JOptionPane.showMessageDialog(
		            this,
		            e.getMessage(),
		            "Invalid Input",
		            JOptionPane.ERROR_MESSAGE
	        );
	        
	    } catch (RuntimeException e) {
	    	
	    	statusLabel.setText(e.getMessage());
	        
            JOptionPane.showMessageDialog(
                    this,
                    "Fatal failure. Avoid chunk population and try again.",
                    "Attempt failure",
                    JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
	    } 
    }
    
    /*
     * Restrictions
     * 
     * This method will check that every requirement is met.
     * End pillar must be between 6 to 37 blocks high.
     * ... TODO (Add more)
     */
    
    private void checkRestrictions(Settings settings) {
    	
        if (settings.pillarSettings().bedrockPos().y() - settings.pillarSettings().endstoneHeight() < 7) {
            throw new IllegalArgumentException("End Pillar can't be that short.");
        }
        
        if (settings.pillarSettings().bedrockPos().y() - settings.pillarSettings().endstoneHeight() > 38) {
            throw new IllegalArgumentException("End Pillar can't be that tall.");
        }
        
    }
    
    private void displaySteps(Simulation sim) {
    	
        JPanel stepsPanel = new JPanel();
        stepsPanel.setLayout(new BoxLayout(stepsPanel, BoxLayout.Y_AXIS));
        
        stepsPanel.add(new JLabel("Please follow the next steps:"));
        
        stepsPanel.add(Box.createVerticalStrut(10));
        
        stepsPanel.add(new JSeparator());
        
        addDelay(stepsPanel, sim.getGametickDelay());
        
        addAdvance(stepsPanel, sim.getAdvanceTimes());
        
        
        JOptionPane.showMessageDialog(
            this,
            stepsPanel,
            "Success!",
            JOptionPane.PLAIN_MESSAGE
        );
    }
    
    private void addDelay(JPanel panel, int delay) {
    	
        panel.add(Box.createVerticalStrut(5));
    	
    	int items = delay / 8;
    	int reducedDelay = delay % 8;

        int[] delayLevers = {1, 2, 4};
        String message = new String();

        for (int lever : delayLevers) {
            if ((reducedDelay & lever) != 0) {
                if (message.length() > 0) {
                    message += (", ");
                }
                message += lever;
            }
        }

        if (message.length() == 0) {
            message += " none";
        }
        
        panel.add(Box.createVerticalStrut(5));
        
        panel.add(new JLabel("Add " + items + " items to the dropper."));
        
        panel.add(Box.createVerticalStrut(5));
        
        panel.add(new JLabel("Flick the delay levers: " + message + "."));
        
        statusLabel.setText(statusLabel.getText() + " | D: " + message + " | I: " + items);
    }
    
    private void addAdvance(JPanel panel, int advance) {

        int[] advanceLevers = {1, 2, 4, 8, 16, 32, 64, 128};
        String message = new String();

        for (int lever : advanceLevers) {
            if ((advance & lever) != 0) {
                if (message.length() > 0) {
                    message += (", ");
                }
                message += lever;
            }
        }

        if (message.length() == 0) {
            message += " none";
        }
        
        panel.add(Box.createVerticalStrut(5));

        panel.add(new JLabel("Flick the advancer levers: " + message + "."));
        statusLabel.setText(statusLabel.getText() + " | A: " + message);
    }
    
}