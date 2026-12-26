package com.cracker.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;

import com.cracker.manipulation.Reversal;
import com.cracker.manipulation.Simulation;
import com.cracker.profiles.Profile;
import com.cracker.profiles.ProfileStorage;
import com.cracker.settings.ReversalSettings;
import com.cracker.settings.Settings;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.MessageKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;
import com.cracker.design.Design;
import com.cracker.design.DesignStorage;
import com.cracker.exception.AppException;
import com.cracker.exception.ExceptionHandler;
import com.cracker.gui.components.TexturedPanel;
import com.cracker.gui.dialog.InfoDialog;
import com.cracker.gui.dialog.ProfileCreationDialog;
import com.cracker.gui.info.InfoPanel;
import com.cracker.gui.reversal.ReversalPanel;
import com.cracker.gui.settings.SettingsPanel;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

@SuppressWarnings("serial")
public class AppWindow  extends JFrame {
	
	private static final String FRAME_NAME = "BedrockCracker";
	
	private static final int DEFAULT_FRAME_WIDTH = 690;
	private static final int DEFAULT_FRAME_HEIGHT = 710;
	
	private static final int MIN_FRAME_WIDTH = 390;
	private static final int MIN_FRAME_HEIGHT = 310;
		
	private static final int MAX_CONTENT_WIDTH = 700;
	private static final int MAX_CONTENT_HEIGHT = 960;
	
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
    	
        setMinimumSize(new Dimension(MIN_FRAME_WIDTH, MIN_FRAME_HEIGHT));
        setLocationRelativeTo(null);
        
        addWindowStateListener(e -> {
            if (e.getOldState() == JFrame.MAXIMIZED_BOTH && e.getNewState() != JFrame.MAXIMIZED_BOTH) {
                setSize(DEFAULT_FRAME_WIDTH, DEFAULT_FRAME_HEIGHT);
                setLocationRelativeTo(null);
            }
        });
        
        SwingUtilities.invokeLater(() -> setExtendedState(JFrame.MAXIMIZED_BOTH));
        
        FlatLightLaf.setup();
        FlatDarkLaf.setup();
    	ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
    	
    	reversalPanel = new ReversalPanel();
    	
    	Translations.INSTANCE.setTranslationListener(this::updateTranslations);
        infoPanel.setDarkModeListener(this::toggleDarkMode);
        infoPanel.setDevModeListener(this::setDevMode);
        settingsPanel.setRunListener(this::runClicked);
        settingsPanel.setStatusListener(this::setStatus);
        reversalPanel.setStatusListener(this::setStatus);
        reversalPanel.setRunListener(this::runClicked);
        
        settingsPanel.setBottomBarLeftComponent(new ProfilePanel());
        
        tabs = new JTabbedPane();
        
        tabs.addTab(null, infoPanel);
        tabs.addTab(null, settingsPanel);
        tabs.addTab(null, reversalPanel);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        statusLabel.setOpaque(true);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.add(tabs, BorderLayout.CENTER);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);
        
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setMaximumSize(new Dimension(MAX_CONTENT_WIDTH, MAX_CONTENT_HEIGHT));
        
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
        setDevMode(false);
    	updateTranslations();
        updateIcons(); updateFontSizes();
    }
    
    private class ProfilePanel extends JPanel {
    	
    	private final JComboBox<String> profileBox= new JComboBox<>();
    	
    	private final ActionListener profileSelection = e -> profileSelected();
    	
    	private ProfilePanel() {
    		
    		setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));

            profileBox.setPrototypeDisplayValue("XXXXXXXXXXX");

            for (String profile : ProfileStorage.INSTANCE.getProfiles().keySet()) {
              profileBox.addItem(profile);
            }

            profileBox.setSelectedIndex(-1);

            JButton saveButton = new JButton("+");
            JButton deleteButton = new JButton("-");

            profileBox.addActionListener(profileSelection);
            saveButton.addActionListener(e -> saveProfileClicked());
            deleteButton.addActionListener(e -> deleteProfileClicked());

            add(profileBox);
            add(saveButton);
            add(deleteButton);
    	}
    	
    	private void profileSelected() {
    		try {
    	        boolean confirmation = InfoDialog.display(
    	        		Translations.INSTANCE.get(OperationKey.LOAD_PROFILE),
    	        		Translations.INSTANCE.get(OperationKey.LOAD_PROFILE.confirmationKey()),
    	        		Translations.INSTANCE.get(OperationKey.LOAD_PROFILE.confirmationMessageKey()),
    	        		InfoDialog.Type.CONFIRMATION
    	        );
    	            if (!confirmation) {
    	            	profileBox.setSelectedIndex(-1);
    	                return;
    	            }
    			
    			String profileName = (String) profileBox.getSelectedItem();
    			Profile profile = ProfileStorage.INSTANCE.getProfile(profileName);
    			
    			Settings settings = profile.settings();
    			ReversalSettings reversalSettings = profile.reversalSettings();
    			
    			settingsPanel.loadSettings(settings);
    			reversalPanel.loadSettings(reversalSettings);
    		
    		} catch (AppException e) {
    			ExceptionHandler.handle(e);
    		}
    	}
    	
    	private void saveProfileClicked() {
    		try {
    			profileBox.removeActionListener(profileSelection);
    			
    	        String profileName = ProfileCreationDialog.display();
    	
    	        if (profileName == null || profileName.isBlank()) return;
    	        
    			Settings settingsData = settingsPanel.generateSettings();
    			ReversalSettings reversalSettings = reversalPanel.generateSettings();
    			
    			if (!ProfileStorage.INSTANCE.getProfiles().containsKey(profileName)) {
    				
    				profileBox.addItem(profileName);
    			}
    			
    			ProfileStorage.INSTANCE.save(new Profile(profileName, settingsData, reversalSettings));
    			
    			profileBox.setSelectedItem(profileName);
    			
    			profileBox.addActionListener(profileSelection);
    			
    		} catch (AppException e){
    			ExceptionHandler.handle(e);
    		}
    	}
    	
    	private void deleteProfileClicked() {
    		try {
    			profileBox.removeActionListener(profileSelection);
    			
    	        String profileName = (String) profileBox.getSelectedItem();
    	
    	        if (profileName == null) return;
    	
    	        boolean confirmation = InfoDialog.display(
    	        		Translations.INSTANCE.get(OperationKey.DELETE_PROFILE),
    	        		Translations.INSTANCE.get(OperationKey.DELETE_PROFILE.confirmationKey()),
    	        		Translations.INSTANCE.get(OperationKey.DELETE_PROFILE.confirmationMessageKey(), profileName),
    	        		InfoDialog.Type.CONFIRMATION
    	        );
    		    
    		    profileBox.removeActionListener(profileSelection);
    		    profileBox.setSelectedIndex(-1);
    		    profileBox.addActionListener(profileSelection);
    	        if (!confirmation) return;
    	
    			ProfileStorage.INSTANCE.delete(profileName);
    				
    	        profileBox.removeItem(profileName);
    	        
    	        profileBox.setSelectedIndex(-1);
    	        
    	        profileBox.addActionListener(profileSelection);
    	        
    		} catch (AppException e) {
    			ExceptionHandler.handle(e);
    		}
    	}
    }
    
    /*
     * Dark Mode
     * 
     * This method simply toggles dark mode. 
     * It selects either FlatDarkLaf or FlatLightLaft, and paints the background panel either with a dark bedrock texture or a light one.
     */
    
    private void toggleDarkMode(Boolean dark) {
    	
        try {
        	
            UIManager.setLookAndFeel(dark ? new FlatDarkLaf() : new FlatLightLaf());
            SwingUtilities.updateComponentTreeUI(this);
            
            String path = (dark) ? "/images/tile_dark.png" : "/images/tile_light.png";
        	backgroundPanel.paint(path);
            

        } catch (Exception e) {
        	
            e.printStackTrace();
        }
    }
    
    private void setDevMode(Boolean dev) {
    	settingsPanel.setDevMode(dev);
    	reversalPanel.setDevMode(dev);
    }
    
    public void updateTranslations() {
        infoPanel.updateTranslations();
        settingsPanel.updateTranslations();
        reversalPanel.updateTranslations();

        tabs.setTitleAt(tabs.indexOfComponent(infoPanel), Translations.INSTANCE.get(MessageKey.INFO));
        tabs.setTitleAt(tabs.indexOfComponent(settingsPanel), Translations.INSTANCE.get(MessageKey.SETTINGS));
        tabs.setTitleAt(tabs.indexOfComponent(reversalPanel), Translations.INSTANCE.get(MessageKey.REVERSAL));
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
        	ReversalSettings reversalSettings = reversalPanel.generateSettings();
        	
	        List<Integer> readings = reversalPanel.generateReadings();
	        
            checkRestrictions(settings);
	        
	        Reversal reversal = new Reversal(reversalSettings, readings, settings.minecraftSettings().version());
	        reversal.reverseSeed();
	        
	        Design design = DesignStorage.INSTANCE.getDesign(settings.designSettings().designName());
            
        	Simulation sim = new Simulation(settings, reversal.getReversedSeed(), design);
        	sim.simulate();
        	
        	statusLabel.setText("Target Seed: " + sim.getTargetSeed());
            
            displaySteps(sim);
	        
	    } catch (AppException e) {
	    	statusLabel.setText(e.getMessage());	
	    	ExceptionHandler.handle(e);
	    }
    }
    
    /*
     * Restrictions
     * 
     * This method will check that every requirement is met.
     * End pillar must be between 6 to 37 blocks high.
     * ... TODO (Add more)
     */
    
    private void checkRestrictions(Settings settings) throws AppException {
    	
        if (settings.pillarSettings().bedrockPos().y - settings.pillarSettings().endstoneHeight() < 7) {
            throw new AppException(
            		OperationKey.SIMULATION,
            		ErrorKey.PILLAR_TOO_SHORT
            	);
        }
        
        if (settings.pillarSettings().bedrockPos().y - settings.pillarSettings().endstoneHeight() > 38) {
            throw new AppException(
            		OperationKey.SIMULATION,
            		ErrorKey.PILLAR_TOO_TALL
            	);
        }
        
    }
    
    private void displaySteps(Simulation sim) {
    	
    	final Integer[] delayLevers = {1, 2, 4};
    	final Integer[] advancerLevers = {1, 2, 4, 8, 16, 32, 64, 128};
        
    	int gametickDelay = sim.getGametickDelay();
    	int advanceTimes = sim.getAdvanceTimes();
    	
        int items = gametickDelay / 8;
    	int redstoneDelay = gametickDelay % 8;
    	
    	List<Integer> delayLeversToFlick = getLeversToFlick(redstoneDelay, delayLevers);
    	List<Integer> advancerLeversToFlick = getLeversToFlick(advanceTimes, advancerLevers);
    	
    	String delayMessage = String.join(", ", delayLeversToFlick.stream().map(String::valueOf).toList());
    	String advancerMessage = String.join(", ", advancerLeversToFlick.stream().map(String::valueOf).toList());
    	
    	InfoDialog.display(
    			Translations.INSTANCE.get(OperationKey.SIMULATION),
    			Translations.INSTANCE.get(OperationKey.SIMULATION.successKey()),
    			Translations.INSTANCE.get(OperationKey.SIMULATION.successMessageKey(), items, delayMessage, advancerMessage),
    			InfoDialog.Type.SUCCESS
    	);
    }
    
    private List<Integer> getLeversToFlick(int number, Integer[] levers) {
    	List<Integer> leversToFlick = new ArrayList<>();
    	
    	for (int lever : levers) {
    		if ((number & lever) != 0) leversToFlick.add(lever);
    	}
    	return leversToFlick;
    }
}