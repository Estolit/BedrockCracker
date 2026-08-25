package com.cracker.gui.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.io.File;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextField;

import com.cracker.design.Design;
import com.cracker.design.DesignBuilder;
import com.cracker.design.DesignStorage;
import com.cracker.exception.AppException;
import com.cracker.exception.ExceptionHandler;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.schematic.Schematic;
import com.cracker.schematic.Schematic.SchematicData;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.MessageKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;
import com.cracker.gui.components.ScrollPane;
import com.cracker.gui.components.NumberField;
import com.cracker.gui.components.SchematicRender;
import com.cracker.gui.components.CenteredLabel;

@SuppressWarnings("serial")
public class DesignCreationDialog extends JPanel {
	
	private JButton generateButton;
	
	private JTextField nameField;
	private EnumMap<MinecraftVersion, JCheckBox> versionChecks;
	private JTextField defaultDelayField;
	private JTextField instantLineField;
	
	private final SchematicRender schematicViewer = new SchematicRender();
	private SchematicData schematicData;
	
	private final DesignBuilder designBuilder = new DesignBuilder();
	
	public DesignCreationDialog() {
    	
    	final int PADDING = 10;
    	
    	setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    	
    	JPanel designGrid = new JPanel(new GridBagLayout());
    	JPanel metadataPanel = metadataPanel();
    	
    	schematicViewer.setMinimumSize(new Dimension(280, 280));
    	schematicViewer.setPreferredSize(new Dimension(280, 280));
    	schematicViewer.setBorder(getBorder());
    	
    	metadataPanel.setPreferredSize(new Dimension(200,100));

    	GridBagConstraints gbc = new GridBagConstraints();
    	gbc.gridy = 0;
    	gbc.insets = new Insets(0, 5, 0, 5);
    	
    	gbc.gridx = 0;
    	gbc.weightx = 1.0;
    	gbc.weighty = 1.0;
    	gbc.fill = GridBagConstraints.BOTH;
    	designGrid.add(schematicViewer, gbc);
    	
    	gbc.gridx = 1;
    	gbc.weightx = 0.0;
    	gbc.weighty = 1.0;
    	gbc.fill = GridBagConstraints.BOTH;
    	designGrid.add(metadataPanel, gbc);
    	
        add(new ScrollPane(designGrid));
        add(new ButtonPanel(), BorderLayout.SOUTH);
	}
	
	private JPanel metadataPanel() {
		
    	JPanel metadataPanel = new JPanel(new GridBagLayout());
    	GridBagConstraints gbc = new GridBagConstraints();

    	gbc.gridx = 0;
    	gbc.gridy = 0;
    	gbc.anchor = GridBagConstraints.NORTHWEST;
    	gbc.fill = GridBagConstraints.HORIZONTAL;
    	gbc.weightx = 1.0;
    	gbc.insets = new Insets(0, 0, 8, 0);
    	
    	addNameEntry(metadataPanel, gbc);
    	gbc.gridy++;
    	addCompatibilityPanel(metadataPanel, gbc);
    	gbc.gridy++;
    	addDefaultDelayEntry(metadataPanel, gbc);
    	gbc.gridy++;
    	addInstantLineEntry(metadataPanel, gbc);
    	
    	return metadataPanel;
	}
	
	private void addNameEntry(JPanel panel, GridBagConstraints gbc) {
		
    	JPanel namePanel = new JPanel();
    	namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
    	
    	namePanel.add(new CenteredLabel("Design name"));
    	namePanel.add(Box.createVerticalStrut(3));
        nameField = new JTextField(5);
        Dimension pref = nameField.getPreferredSize();
        nameField.setMaximumSize(new Dimension(pref.width*3, pref.height*4));
        namePanel.add(nameField);
        namePanel.add(Box.createVerticalStrut(3));
        
        panel.add(namePanel, gbc);
	}
	
    private void addCompatibilityPanel(JPanel panel, GridBagConstraints gbc) {
    	
        JPanel compatibilityPanel = new JPanel();
        compatibilityPanel.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        compatibilityPanel.setLayout(new BoxLayout(compatibilityPanel, BoxLayout.Y_AXIS));

        JLabel compatibilityLabel = new JLabel("Compatible versions");
        compatibilityPanel.add(compatibilityLabel);
        
        compatibilityPanel.add(Box.createVerticalStrut(5));
        
        versionChecks = new EnumMap<>(MinecraftVersion.class);
        
		for (MinecraftVersion version : Minecraft.AVAILABLE_VERSION_LIST) {
			
			JCheckBox versionCheck = new JCheckBox(version.toString());
			versionCheck.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
			compatibilityPanel.add(versionCheck);
		    versionChecks.put(version, versionCheck);
		}
        
        compatibilityPanel.add(Box.createVerticalStrut(5));
        
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.add(compatibilityPanel);

        panel.add(wrapper, gbc);

    }
	
    private void addDefaultDelayEntry(JPanel panel, GridBagConstraints gbc) {
    	
    	JPanel defaultDelayPanel = new JPanel();
    	defaultDelayPanel.setLayout(new BoxLayout(defaultDelayPanel, BoxLayout.Y_AXIS));
    	
    	defaultDelayPanel.add(new CenteredLabel(Translations.INSTANCE.get(MessageKey.DEFAULT_DELAY)));
    	defaultDelayPanel.add(Box.createVerticalStrut(3));
        defaultDelayField = new NumberField(5);
        defaultDelayPanel.add(defaultDelayField);
        defaultDelayPanel.add(Box.createVerticalStrut(3));
        
        panel.add(defaultDelayPanel, gbc);
    }
	
	private void addInstantLineEntry(JPanel panel, GridBagConstraints gbc) {
		
    	JPanel instantLinePanel = new JPanel();
    	instantLinePanel.setLayout(new BoxLayout(instantLinePanel, BoxLayout.Y_AXIS));
    	
    	instantLinePanel.add(new CenteredLabel(Translations.INSTANCE.get(MessageKey.INSTANT_LINE_CALLS)));
    	instantLinePanel.add(Box.createVerticalStrut(3));
        instantLineField = new NumberField(5);
        instantLinePanel.add(instantLineField);
        instantLinePanel.add(Box.createVerticalStrut(3));
        
        panel.add(instantLinePanel, gbc);
	}
	
	private class ButtonPanel extends JPanel {
    	
    	private ButtonPanel() {

    		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        	
            JPanel bottomPanel = new JPanel(new BorderLayout());
            
            JPanel buttonPanel = new JPanel();
            
            JButton schematicButton = new JButton(Translations.INSTANCE.get(MessageKey.SCHEMATIC));
            schematicButton.setToolTipText("If you have selected a custom design, please provide a 15x15 chunk .schematic file of your setup.");
            
            schematicButton.addActionListener(e -> loadSchematic());
            
            generateButton = new JButton(Translations.INSTANCE.get(MessageKey.SAVE));
            generateButton.setEnabled(false);
            
            generateButton.addActionListener(e -> generateJson());
            
            buttonPanel.add(schematicButton);
            buttonPanel.add(generateButton);
            
            bottomPanel.add(buttonPanel, BorderLayout.EAST);
            
            add(Box.createVerticalStrut(5));
            add(new JSeparator());
            add(Box.createVerticalStrut(10));
            
            add(bottomPanel);
    	}
    }
	
	private void loadSchematic() {
		try {
	    	FileDialog schematicDialog = null;
	    	
	        schematicDialog = new FileDialog(schematicDialog, Translations.INSTANCE.get(OperationKey.READ_SCHEMATIC), FileDialog.LOAD);
	        schematicDialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".schematic"));
	        schematicDialog.setVisible(true);
	        
	        String fileName = schematicDialog.getFile();
	        String dirName = schematicDialog.getDirectory();
	        
	        if (fileName == null || dirName == null) throw new AppException(
	        		OperationKey.READ_SCHEMATIC,
	        		ErrorKey.FILE_NOT_FOUND,
	        		fileName,
	        		dirName
	        	);
	        	
            File schematicFile = new File(dirName, fileName);
            
        	schematicData = Schematic.load(schematicFile);
			schematicViewer.loadSchematic(schematicData);
			generateButton.setEnabled(true);
				
        } catch (AppException e) {
        	generateButton.setEnabled(false);
        	ExceptionHandler.handle(e);
        }
    }
	
	private void generateJson() {
		try {
			String designName = nameField.getText();
			
			List<MinecraftVersion> compatibleVersions = new ArrayList<>();
			
			for (var versionCheckEntry : versionChecks.entrySet()) {
				
			    if (versionCheckEntry.getValue().isSelected()) compatibleVersions.add(versionCheckEntry.getKey());
			}
			
			int defaultDelay = Integer.parseInt(defaultDelayField.getText()); 
			int instantLineCalls = Integer.parseInt(instantLineField.getText());
	        
			Design design = designBuilder.build(designName, compatibleVersions, defaultDelay, instantLineCalls, schematicData);
			
			DesignStorage.INSTANCE.save(design);
			
		    InfoDialog.display(
		    		Translations.INSTANCE.get(OperationKey.SAVE_DESIGN),
		            Translations.INSTANCE.get(OperationKey.SAVE_DESIGN.successKey()),
		            Translations.INSTANCE.get(OperationKey.SAVE_DESIGN.successMessageKey(), designName),
		            InfoDialog.Type.SUCCESS
		    );
		    
		} catch (AppException e) {
			ExceptionHandler.handle(e);
		}
	}
	
	public static void display() {

		Window owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
		
		JDialog dialog = new JDialog(
			owner,
			Translations.INSTANCE.get(OperationKey.SAVE_DESIGN),
			JDialog.ModalityType.APPLICATION_MODAL
		);

		dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		dialog.setResizable(false);

		DesignCreationDialog panel = new DesignCreationDialog();

		dialog.setContentPane(panel);
		dialog.pack();
		dialog.setLocationRelativeTo(owner);
		dialog.setVisible(true);
	}
}
