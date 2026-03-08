package com.cracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FileDialog;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

public class GUI {


    //privates


    private JFrame frame;
    private JTabbedPane tabs;
    private static final float BASE_FONT_SIZE = 14f;

    private JComboBox<String> versionBox;
    private JCheckBox savestateCheck;

    private JTextField playerChunkXField;
    private JTextField playerChunkYField;
    private JTextField playerChunkZField;

    private JTextField width;
    private JCheckBox multiplayerCheck;
    private JTextField renderDistanceField;
    private JTextField playerNumberField;
    private JPanel mobSwitchPanel;
    private JLabel initialTickLabel;
    private JTextField initialTickField;
    private JComboBox<String> designBox;

    private final List<JTextField> hopperFields = new ArrayList<>();
    
    private JLabel resultLabel;
    private JLabel schematicLabel;

    private JTextField gameticksField;
    private JTextField endstoneField;
    private JTextField bedrockXField;
    private JTextField bedrockYField;
    private JTextField bedrockZField;
    private File schematicFile;
    private JPanel schematicFileRow;
    private JButton downloadDesignButton;

    private JTextField controlPlayerXField;
    private JTextField controlPlayerYField;
    private JTextField controlPlayerZField;
    private JTextField extraPlayerXField;
    private JTextField extraPlayerYField;
    private JTextField extraPlayerZField;

    private JCheckBox devMode;
    private JCheckBox widthEnabledCheck;

    private JButton runButton;
    private static final String RELEASE_DOWNLOAD_URL = "https://github.com/OWNER/REPO/releases/latest";

    public void show() {
        frame = new JFrame("Bedrock Item RNG");
        URL iconUrl = App.class.getResource("/icon.png");
        frame.setIconImage(Toolkit.getDefaultToolkit().getImage(iconUrl));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        tabs = new JTabbedPane();

        createInfoPanel();
        createSettingsPanel();
        createSetupPanel();
        createCrackerPanel();

        resultLabel = new JLabel(" ");
        resultLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(tabs, BorderLayout.CENTER);
        mainPanel.add(resultLabel, BorderLayout.SOUTH);

        frame.setContentPane(mainPanel);
        frame.setSize(580, 500);
        frame.setResizable(true);
        
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateFontSizes();
            }
        });
        
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    
    private void updateFontSizes() {
        int width = frame.getWidth();
        int height = frame.getHeight();
        // Scale down on smaller windows and only a mild scale up on larger ones.
        float base = Math.min(width, height) / 600f;
        float scaleFactor = Math.max(0.75f, Math.min(1.10f, base));
        float newFontSize = BASE_FONT_SIZE * scaleFactor;
        
        updateComponentFonts(frame, newFontSize);
    }
    
    private void updateComponentFonts(java.awt.Component component, float fontSize) {
        if (component instanceof javax.swing.JComponent) {
            Font currentFont = component.getFont();
            if (currentFont != null) {
                component.setFont(currentFont.deriveFont(fontSize));
            }
        }
        
        if (component instanceof java.awt.Container) {
            for (java.awt.Component child : ((java.awt.Container) component).getComponents()) {
                updateComponentFonts(child, fontSize);
            }
        }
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
                frame,
                reason + "\nThe URL was copied to your clipboard:\n" + url,
                title,
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                frame,
                reason + "\nPlease open this URL manually:\n" + url,
                title,
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private JLabel createLinkLabel(String text, String url) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.CYAN);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openInBrowser(url, "Open Link");

            }
        });

        return label;
    }

    private JLabel centeredLabel(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        return label;
    }

    private static JTextField createNumberField(int columns) {
        JTextField field = new JTextField(columns);
        field.setHorizontalAlignment(JTextField.CENTER);

        Dimension pref = field.getPreferredSize();
        field.setMaximumSize(new Dimension(pref.width*4, pref.height*2));

        field.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '-' && c != '\b') {
                    e.consume();
                }
            }
        });

        return field;
    }


    private void createInfoPanel() {
        JPanel helpPanel = new JPanel(new BorderLayout());
        helpPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome!");
        content.add(welcome);
        content.add(Box.createVerticalStrut(8));

        content.add(createLinkLabel(
                "In depth tutorial",
                "https://shattereddisk.github.io/rickroll/rickroll.mp4"
        ));

        content.add(Box.createVerticalStrut(4));

        content.add(createLinkLabel(
                "GitHub repository",
                "https://github.com/Estolit/BedrockCracker"
        ));

        content.add(Box.createHorizontalStrut(8));

        helpPanel.add(content, BorderLayout.NORTH);

        JPanel credits = new JPanel();
        credits.setLayout(new BoxLayout(credits, BoxLayout.Y_AXIS));
        credits.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JSeparator sep = new JSeparator();
        credits.add(sep);
        credits.add(Box.createVerticalStrut(6));

        JLabel creditTitle = new JLabel("Credits");
        creditTitle.setFont(creditTitle.getFont().deriveFont(creditTitle.getFont().getStyle() | java.awt.Font.BOLD));
        credits.add(creditTitle);

        credits.add(Box.createVerticalStrut(4));

        credits.add(createLinkLabel(
                "Estolit - Documentation and development",
                "https://github.com/Estolit/"
        ));
        credits.add(createLinkLabel(
                "Kittycat7J - Logger and development",
                "https://github.com/Kittycat7J"
        ));
        credits.add(createLinkLabel(
                "Matthew Bolan - LattiCG",
                "https://github.com/mjtb49"
        ));

        helpPanel.add(credits, BorderLayout.SOUTH);

        devMode = new JCheckBox("Developer Mode");

        helpPanel.add(devMode);

        tabs.addTab("Info", helpPanel);
    }


    private void createSettingsPanel() {
        JPanel mainRow = new JPanel();
        mainRow.setLayout(new BoxLayout(mainRow, BoxLayout.X_AXIS));
        
        JPanel leftPanel = new JPanel(); // your existing leftPanel
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        rightPanel.setVisible(false);
        rightPanel.setEnabled(false);

        JLabel versionLabel = new JLabel("Game Version");
        versionLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        leftPanel.add(versionLabel);
        leftPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(Box.createVerticalStrut(5));
        // version dropdown
        versionBox = new JComboBox<>(new String[]{"1.5", "1.6", "1.7", "1.8"});
        versionBox.setSelectedIndex(0);
        versionBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        Dimension pref = versionBox.getPreferredSize();
        versionBox.setMaximumSize(new Dimension(pref.width*2, pref.height*2));
        leftPanel.add(versionBox);

        // Add multiplayer checkbox
        multiplayerCheck = new JCheckBox("Multiplayer");
        multiplayerCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(multiplayerCheck);
        
        // player number input (only used for multiplayer)

        JLabel playerNumberLabel = new JLabel("Number of Extra Players");
        playerNumberLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(playerNumberLabel);
        playerNumberField = createNumberField(4);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(playerNumberField);
        playerNumberField.setEnabled(false);
        playerNumberField.setVisible(false);
        playerNumberLabel.setVisible(false);
        //render distance input
        JLabel renderDistanceLabel = new JLabel("Render Distance");
        renderDistanceLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(renderDistanceLabel);
        renderDistanceField = createNumberField(4);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(renderDistanceField);

        // Add action listener for render distance
        renderDistanceField.addActionListener(e -> {
            if (!renderDistanceField.getText().isEmpty()) {
                Settings.renderDistance = Integer.parseInt(renderDistanceField.getText().trim());
            }
        });



        // Add action listener for player number
        playerNumberField.addActionListener(e -> {
            if (!playerNumberField.getText().isEmpty()) {
                Settings.numPlayers = Integer.parseInt(playerNumberField.getText().trim());
            }
        });

        // multi select for which mob switches were made
        mobSwitchPanel = new JPanel();
        mobSwitchPanel.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        mobSwitchPanel.setLayout(new BoxLayout(mobSwitchPanel, BoxLayout.Y_AXIS));
        mobSwitchPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel mobSwitchLabel = new JLabel("Mob Switches");
        mobSwitchLabel.setFont(mobSwitchLabel.getFont().deriveFont(mobSwitchLabel.getFont().getStyle() | java.awt.Font.BOLD));
        mobSwitchPanel.add(mobSwitchLabel);

        // add checkboxes for each mob
        String[] mobs = {"Hostile", "Passive", "Ambient", "Water"};
        for (String mob : mobs) {
            JCheckBox checkBox = new JCheckBox(mob);
            checkBox.addActionListener(e -> {
                updateMobSwitches();
                if (Objects.equals(checkBox.getText(), "Passive")) {
                    System.out.println("Passive mob switch toggled: " + checkBox.isSelected());
                    initialTickField.setVisible(!checkBox.isSelected());
                    initialTickField.setEnabled(!checkBox.isSelected());
                    initialTickLabel.setVisible(!checkBox.isSelected());
                    initialTickField.setEnabled(!checkBox.isSelected());
                }
            });
            mobSwitchPanel.add(checkBox);
        }

        leftPanel.add(mobSwitchPanel);

        //savestate checkbox
        savestateCheck = new JCheckBox("Use Savestates");
        savestateCheck.setSelected(true);
        savestateCheck.setAlignmentX(JCheckBox.CENTER_ALIGNMENT);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(savestateCheck);


        // dropdown for design options including only things that are filtered by the version dropdown and savestate checkbox getDesign() function

        designBox = new JComboBox<>();
        designBox.setSelectedIndex(-1);
        designBox.setAlignmentX(JComboBox.CENTER_ALIGNMENT);
        Dimension pref2 = designBox.getPreferredSize();
        designBox.setMaximumSize(new Dimension(pref2.width*4, pref2.height*2));
        leftPanel.add(Box.createVerticalStrut(3));

        // custom design schematic file import (moved to left panel under design)
        JLabel schematicFileSelectLabel = centeredLabel("15x15 chunk .schematic for custom design");
        schematicFileSelectLabel.setVisible(false);
        schematicFileSelectLabel.setEnabled(false);
        schematicFileRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        JButton schematicChooseButton = new JButton("Choose .schematic");
        JLabel schematicSelectedLabel = new JLabel("No file selected");
        schematicFileRow.add(schematicChooseButton);
        schematicFileRow.add(schematicSelectedLabel);
        schematicFileRow.setVisible(false);
        schematicFileRow.setEnabled(false);
        downloadDesignButton = new JButton("Download Design");
        downloadDesignButton.setAlignmentX(JComponent.CENTER_ALIGNMENT);
//        downloadDesignButton.setVisible(false);
//        downloadDesignButton.setEnabled(false);
        schematicChooseButton.addActionListener(e -> {
            FileDialog dialog = new FileDialog(frame, "Select .schematic file", FileDialog.LOAD);
            dialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".schematic"));
            dialog.setVisible(true);
            String fileName = dialog.getFile();
            String dirName = dialog.getDirectory();
            if (fileName != null && dirName != null) {
                schematicFile = new File(dirName, fileName);
                schematicSelectedLabel.setText(schematicFile.getName());
            }
        });

        downloadDesignButton.addActionListener(e -> {
            openInBrowser(RELEASE_DOWNLOAD_URL, "Download Unavailable");
        });
        // x y z coords for control player and for extra players on the right side of the gui
        // move to be next to the other fields instead of below

        JLabel playerLocalCoordsLabel = centeredLabel("Player Local Chunk Coords");
        rightPanel.add(playerLocalCoordsLabel);
        // rightPanel.add(Box.createVerticalStrut(5));

        JPanel controlPlayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        controlPlayerXField = createNumberField(4);
        controlPlayerYField = createNumberField(4);
        controlPlayerZField = createNumberField(4);

        controlPlayerRow.add(new JLabel("X"));
        controlPlayerRow.add(controlPlayerXField);
        controlPlayerRow.add(new JLabel("Y"));
        controlPlayerRow.add(controlPlayerYField);
        controlPlayerRow.add(new JLabel("Z"));
        controlPlayerRow.add(controlPlayerZField);

        rightPanel.add(controlPlayerRow);

        JLabel extraPlayerLocalCoordsLabel = centeredLabel("Extra Player Local Chunk Coords");
        rightPanel.add(extraPlayerLocalCoordsLabel);
        // rightPanel.add(Box.createVerticalStrut(3));

        JPanel extraPlayerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        extraPlayerXField = createNumberField(4);
        extraPlayerYField = createNumberField(4);
        extraPlayerZField = createNumberField(4);

        extraPlayerRow.add(new JLabel("X"));
        extraPlayerRow.add(extraPlayerXField);
        extraPlayerRow.add(new JLabel("Y"));
        extraPlayerRow.add(extraPlayerYField);
        extraPlayerRow.add(new JLabel("Z"));
        extraPlayerRow.add(extraPlayerZField);

        rightPanel.add(extraPlayerRow);
        extraPlayerLocalCoordsLabel.setVisible(false);
        extraPlayerLocalCoordsLabel.setEnabled(false);
        extraPlayerRow.setVisible(false);
        extraPlayerRow.setEnabled(false);

        designBox.removeAllItems();
        for (String design : getDesigns(Settings.gameVersion, savestateCheck.isSelected())) {
            designBox.addItem(design);
        }
        designBox.setSelectedIndex(0);
        mainRow.revalidate();
        versionBox.addActionListener(e -> {
            Object selected = versionBox.getSelectedItem();
            // Update Settings
            assert selected != null;
            Settings.gameVersion = selected.toString();

            designBox.removeAllItems();
            for (String design : getDesigns(Settings.gameVersion, savestateCheck.isSelected())) {
                designBox.addItem(design);
            }
            designBox.setSelectedIndex(0);
            mainRow.revalidate();
        });

        savestateCheck.addActionListener(e -> {
            Object selected = versionBox.getSelectedItem();
            if (selected != null && !selected.toString().isEmpty()) {

                List<String> designs = getDesigns(Objects.requireNonNull(versionBox.getSelectedItem()).toString(), savestateCheck.isSelected());
                designBox.removeAllItems();
                for (String design : designs) {
                    designBox.addItem(design);
                }
                designBox.setSelectedIndex(0);
                mainRow.revalidate();
            }
        });

        leftPanel.add(designBox);
        leftPanel.add(Box.createVerticalStrut(3));
        leftPanel.add(schematicFileSelectLabel);
        leftPanel.add(schematicFileRow);
        downloadDesignButton.setMaximumSize(new Dimension(pref2.width*4, pref2.height*2));
        leftPanel.add(downloadDesignButton);
        designBox.addActionListener(e -> {
            Object selected = designBox.getSelectedItem();
            if (selected != null && !selected.toString().isEmpty()) {
                Settings.design = selected.toString();
            }
            // only show left panel if custom design is selected
            boolean isCustom = selected != null && selected.toString().equals("custom");
            
            rightPanel.setVisible(isCustom);
            rightPanel.setEnabled(isCustom);
            savestateCheck.setVisible(!isCustom);
            savestateCheck.setEnabled(!isCustom);
            schematicFileSelectLabel.setVisible(isCustom);
            schematicFileSelectLabel.setEnabled(isCustom);
            schematicFileRow.setVisible(isCustom);
            schematicFileRow.setEnabled(isCustom);
            downloadDesignButton.setVisible(!isCustom);
            downloadDesignButton.setEnabled(!isCustom);
            mainRow.revalidate();
        });


        // event listener for multiplayer checkbox to show/hide player number field and label
        multiplayerCheck.addActionListener(e -> {
            boolean enabled = multiplayerCheck.isSelected();
            // show or hide the player number field and label based on the multiplayer checkbox
            playerNumberField.setEnabled(enabled);
            playerNumberField.setVisible(enabled);

            playerNumberLabel.setVisible(enabled);

            extraPlayerLocalCoordsLabel.setEnabled(enabled);
            extraPlayerLocalCoordsLabel.setVisible(enabled);
            extraPlayerRow.setEnabled(enabled);
            extraPlayerRow.setVisible(enabled);

            // Update Settings
            Settings.multiplayer = enabled;
            if (enabled) {
                playerLocalCoordsLabel.setText("Controlling Player Local Chunk Coords");

            } else {
                Settings.numPlayers = 1;
                playerLocalCoordsLabel.setText("Player Local Chunk Coords");
            }

            // update the layout to account for the visibility         ate();
        });

        playerNumberField.getDocument().addDocumentListener(new DocumentListener() {
             @Override
            public void insertUpdate(DocumentEvent e) {
                update();
             }
            @Override
            public void removeUpdate(DocumentEvent e) {
                update();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {

            }
            private void update() {
                if (!playerNumberField.getText().isEmpty()) {
                    Settings.numPlayers = Integer.parseInt(playerNumberField.getText().trim()) + 1;
                    if (Settings.numPlayers < 2) {
                        Settings.numPlayers = 2;
                    }
                    if (Settings.numPlayers > 2) {
                        extraPlayerLocalCoordsLabel.setText("Extra Players Local Chunk Coords");
                    } else {
                        extraPlayerLocalCoordsLabel.setText("Extra Player Local Chunk Coords");
                    }

                } else {
                    Settings.numPlayers = 2;
                    extraPlayerLocalCoordsLabel.setText("Extra Player Local Chunk Coords");

                }
                mainRow.revalidate();
            }

        });

//        versionBox.addActionListener(e -> {
//            String selected = (String) versionBox.getSelectedItem();
//            boolean enabled = selected != null && !selected.trim().isEmpty();
//
//            tabs.setEnabledAt(tabs.indexOfTab("Setup"), enabled);
//            tabs.setEnabledAt(tabs.indexOfTab("Cracker"), enabled);
//        });
        mainRow.add(leftPanel);
        mainRow.add(rightPanel);

        JScrollPane settingsScroll = new JScrollPane(mainRow);
        settingsScroll.setBorder(BorderFactory.createEmptyBorder());
        settingsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        settingsScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        settingsScroll.getVerticalScrollBar().setUnitIncrement(16);
        settingsScroll.getHorizontalScrollBar().setUnitIncrement(16);
        tabs.addTab("Settings", settingsScroll);
    }

    private void createSetupPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        panel.add(centeredLabel("Gameticks (Cracking → End Pillar)"));
        panel.add(Box.createVerticalStrut(3));
        gameticksField = createNumberField(5);
        panel.add(gameticksField);
        panel.add(Box.createVerticalStrut(3));
        initialTickLabel = centeredLabel("Total world ticks modulus 400");
        panel.add(initialTickLabel);
        panel.add(Box.createVerticalStrut(3));
        initialTickField = createNumberField(5);
        initialTickField.setToolTipText("Passive mobs spawn every 400 ticks synced to the total world ticks.\nIf you cant detirmine the total world time to % 400 accuracy you need make a passive switch");
        panel.add(initialTickField);
        panel.add(Box.createVerticalStrut(3));
        panel.add(centeredLabel("Endstone platform height"));
        panel.add(Box.createVerticalStrut(3));
        endstoneField = createNumberField(5);
        panel.add(endstoneField);
        panel.add(Box.createVerticalStrut(5));

        panel.add(centeredLabel("Pillar width"));
        panel.add(Box.createVerticalStrut(5));
        JPanel widthRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        widthEnabledCheck = new JCheckBox();
        width = createNumberField(4);
        width.setAlignmentX(JTextField.CENTER_ALIGNMENT);
        width.setEnabled(false);
        widthEnabledCheck.addActionListener(e ->
        		width.setEnabled(widthEnabledCheck.isSelected())
        );
        widthRow.add(widthEnabledCheck);
        widthRow.add(width);
        panel.add(widthRow);
        panel.add(Box.createVerticalStrut(12));

        panel.add(centeredLabel("Bedrock position"));
        panel.add(Box.createVerticalStrut(5));
        JPanel bedrockRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        bedrockXField = createNumberField(4);
        bedrockYField = createNumberField(4);
        bedrockZField = createNumberField(4);
        bedrockRow.add(new JLabel("X"));
        bedrockRow.add(bedrockXField);
        bedrockRow.add(new JLabel("Y"));
        bedrockRow.add(bedrockYField);
        bedrockRow.add(new JLabel("Z"));
        bedrockRow.add(bedrockZField);
        panel.add(Box.createVerticalStrut(5));
        panel.add(bedrockRow);

        playerChunkXField = createNumberField(4);
        playerChunkYField = createNumberField(4);
        playerChunkZField = createNumberField(4);
        final JLabel playerChunkLabel = centeredLabel("Player Chunk Coords");
        playerChunkLabel.setToolTipText("The chunk coordinates where the controll panel is built");
        panel.add(playerChunkLabel);
        JPanel playerChunkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        playerChunkRow.add(new JLabel("X"));
        playerChunkRow.add(playerChunkXField);
        playerChunkRow.add(new JLabel("Y"));
        playerChunkRow.add(playerChunkYField);
        playerChunkRow.add(new JLabel("Z"));
        playerChunkRow.add(playerChunkZField);
        panel.add(Box.createVerticalStrut(5));
        panel.add(playerChunkRow);

        JPanel buttonPanel = new JPanel();
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearClicked("setupTab"));
        buttonPanel.add(clearButton);

        JButton testButton = new JButton("Test");

        buttonPanel.add(testButton);
        testButton.setEnabled(false);
        testButton.setVisible(false);
        //if dev mode is on in the info tab
        devMode.addActionListener(e -> {
            testButton.setEnabled(devMode.isSelected());
            testButton.setVisible(devMode.isSelected());
        });

        testButton.addActionListener(e -> {
            bedrockXField.setText("21");
            bedrockYField.setText("13");
            bedrockZField.setText("6");
            gameticksField.setText("1000");
            initialTickField.setText("200");
            endstoneField.setText("0");
        });

        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        tabs.addTab("Setup", panel);
    }

    private void createCrackerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel grid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;

        for (int i = 0; i < 16; i++) {
            gbc.gridx = i % 4;
            gbc.gridy = i / 4;

            JPanel cell = new JPanel();
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            JLabel label = new JLabel("Hopper " + (i + 1));
            label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            JTextField field = createNumberField(4);
            field.setAlignmentX(JTextField.CENTER_ALIGNMENT);
            hopperFields.add(field);

            cell.add(label);
            cell.add(Box.createVerticalStrut(5));
            cell.add(field);
            grid.add(cell, gbc);
        }

        JPanel buttonPanel = new JPanel();
        runButton = new JButton("Run");
        runButton.setEnabled(false);
        JButton crackButton = new JButton("Crack");
        JButton clearButton = new JButton("Clear");
        runButton.addActionListener(e -> runClicked());
        crackButton.addActionListener(e -> crackClicked());
        clearButton.addActionListener(e -> clearClicked("crackerTab"));
        buttonPanel.add(runButton);
        buttonPanel.add(crackButton);
        buttonPanel.add(clearButton);
        JButton testButton = new JButton("Test");

        buttonPanel.add(testButton);
        testButton.setEnabled(false);
        testButton.setVisible(false);
        //if dev mode is on in the info tab
        devMode.addActionListener(e -> {
            testButton.setEnabled(devMode.isSelected());
            testButton.setVisible(devMode.isSelected());
        });

        testButton.addActionListener(e -> {
            List<Integer> readings = List.of(11, 3, 9, 7, 15, 0, 0, 13, 7, 5, 7, 0, 9, 6, 8, 8);
            for (JTextField field : hopperFields) {
                field.setText(readings.get(hopperFields.indexOf(field)).toString());
            }
            panel.revalidate();
        });

        panel.add(grid, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        tabs.addTab("Cracker", panel);
    }

	private void crackClicked() {
	    try {
	
	        List<Integer> readings = new ArrayList<>();
	        for (JTextField field : hopperFields) {
	            readings.add(Integer.valueOf(field.getText().trim()));
	        }
	//        readings = List.of(11, 3, 9, 7, 15, 0, 0, 13, 7, 5, 7, 0, 9, 6, 8, 8);
	        Cracker.crackSeed(readings);
	
	        resultLabel.setText("Cracked Seed: " + Cracker.cracked);
	
	        runButton.setEnabled(true);
	
	    } catch (NumberFormatException e) {
	        JOptionPane.showMessageDialog(
	            frame,
	            "Please enter valid numbers in all fields (Cracker)",
	            "Invalid Input",
	            JOptionPane.ERROR_MESSAGE
	        );
	    } catch (RuntimeException e) {
	        resultLabel.setText("No seed found");
	        runButton.setEnabled(false);
	    }
	}

    private void runClicked() {
        System.out.println("run clicked");
        updatePosFeilds();
        if (Settings.design.contains("custom") && (Settings.mobSwitches != null ? Settings.mobSwitches.size() < 4 : true) /* no need for heightmap if no mob spawning */) {
            if (schematicFile != null) {
                Designs.loadHeightmap(schematicFile,"custom");
            } else if (!new File(Settings.design + "_" + Settings.gameVersion + ".json").isFile()) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please upload a schematic",
                    "No Input Schematic",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
        }
        try {
        	
        	// Schematic reading and heightmap initialization.
                
            Settings.schematic = SchematicLoader.load(schematicFile);
                
            Settings.heightMap = new HeightMap();
            
            // Coordinate correction for negative zero values.
        	
            String xText = bedrockXField.getText().trim();
            int x;
            if (xText.equals("-0")) {
                x = -16;
            } else {
                x = Integer.parseInt(xText);
            }
            String zText = bedrockZField.getText().trim();
            
            int z;
            if (zText.equals("-0")) {
                z = -16;
            } else {
                z = Integer.parseInt(zText);
            }
            
            // Pillar height calculation and boundaries.
            
            int y = Integer.parseInt(bedrockYField.getText().trim());
            int platformHeight = Integer.parseInt(endstoneField.getText().trim());
            int pillarHeight = y - platformHeight;
            if (pillarHeight < 7) {
                throw new IllegalArgumentException("End Pillar can't be that short.");
            }
            if (pillarHeight > 38) {
                throw new IllegalArgumentException("End Pillar can't be that tall.");
            }
            
            int pillarWidth = -1;
            boolean forceWidth = widthEnabledCheck.isSelected();
            if (forceWidth) {
            	pillarWidth = Integer.parseInt(width.getText());
            }
            
            // 
            
            int gameticks = Integer.parseInt(gameticksField.getText().trim());
            Settings.initialTick = Integer.parseInt(initialTickField.getText().trim()) % 400;
            String version = (String) versionBox.getSelectedItem();
            System.out.println("Minecraft version: " + version);

            Cracker.pillarData pData = new Cracker.pillarData(x, z, pillarHeight, pillarWidth, forceWidth);

            Cracker.run(gameticks, pData);

            resultLabel.setText("Target Seed: " + Cracker.target + ". Advance " + Simulation.advanceTimes + " times."); // Change eventually

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                frame,
                "Please enter valid numbers in all fields (Setup)",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                frame,
                e.getMessage(),
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
		} catch (IOException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Unless all mobswitches are selected, a schematic file must be selected in order to simulate mob spawning algorithm.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
                );
		}
    }
    private void clearClicked(String tab) {
        // add confirmation dialog
        int response = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to clear all fields in this tab?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION
        );
        if (response != JOptionPane.YES_OPTION) {
            return;
        }
        if ("crackerTab".equals(tab)) {
            for (JTextField field : hopperFields) {
                field.setText("");
            }
        runButton.setEnabled(false);
        } else if ("setupTab".equals(tab)) {
            gameticksField.setText("");
            endstoneField.setText("");
            width.setText("");
            bedrockXField.setText("");
            bedrockYField.setText("");
            bedrockZField.setText("");
        }
        
        resultLabel.setText("Cleared");
    }

    private void updateMobSwitches() {
        Settings.mobSwitches = new ArrayList<>();
        for (java.awt.Component comp : mobSwitchPanel.getComponents()) {
            if (comp instanceof JCheckBox checkBox) {
                if (checkBox.isSelected()) {
                    Settings.mobSwitches.add(checkBox.getText());
                }
            }
        }
    }

    private void updatePosFeilds() {
        if (!playerChunkXField.getText().isEmpty() && !playerChunkYField.getText().isEmpty() && !playerChunkZField.getText().isEmpty()) {
            Settings.playerChunk[0] = Integer.parseInt(playerChunkXField.getText().trim());
            Settings.playerChunk[1] = Integer.parseInt(playerChunkYField.getText().trim());
            Settings.playerChunk[2] = Integer.parseInt(playerChunkZField.getText().trim());
        }

        if (!controlPlayerXField.getText().isEmpty() && !controlPlayerYField.getText().isEmpty() && !controlPlayerZField.getText().isEmpty()) {
            Designs.customControlledPlayerCoords[0] = Integer.parseInt(controlPlayerXField.getText().trim());
            Designs.customControlledPlayerCoords[1] = Integer.parseInt(controlPlayerYField.getText().trim());
            Designs.customControlledPlayerCoords[2] = Integer.parseInt(controlPlayerZField.getText().trim());
        }

        if (!extraPlayerXField.getText().isEmpty() && !extraPlayerYField.getText().isEmpty() && !extraPlayerZField.getText().isEmpty()) {
            Designs.customExtraPlayerCoords[0] = Integer.parseInt(extraPlayerXField.getText().trim());
            Designs.customExtraPlayerCoords[1] = Integer.parseInt(extraPlayerYField.getText().trim());
            Designs.customExtraPlayerCoords[2] = Integer.parseInt(extraPlayerZField.getText().trim());
        }

    }

    public List<String> getDesigns(String version, boolean savestate) {
        List<String> matches = new ArrayList<>();

        for (Map<String, Object> design : Designs.designs) {
            @SuppressWarnings("unchecked") List<String> versions = (List<String>) design.get("versions");
            boolean versionMatches = (versions == null) || versions.contains(version);
            Object savestateObj = design.get("savestate");
            boolean designSavestate = (savestateObj instanceof Boolean) && (Boolean) savestateObj;
            boolean savestateMatches = (savestateObj == null) || (designSavestate == savestate);

            if (versionMatches && savestateMatches) {
                matches.add((String) design.get("name"));
            }

        }

        return matches;
    }

}
