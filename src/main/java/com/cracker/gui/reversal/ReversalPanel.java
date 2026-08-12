package com.cracker.gui.reversal;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.cracker.gui.AppWindow;
import com.cracker.gui.settings.SettingsPanel;
import com.cracker.gui.components.ScrollPane;
import com.cracker.gui.components.NumberField;

@SuppressWarnings("serial")
public class ReversalPanel extends JPanel {
	
  private static final ImageIcon TNT_ICON = new ImageIcon(SettingsPanel.class.getResource("/images/tnt.png"));
  private static final ImageIcon TNT_ANIMATION = new ImageIcon(SettingsPanel.class.getResource("/images/tnt.gif"));
  private static final ImageIcon EXPLOSION_ANIMATION = new ImageIcon(SettingsPanel.class.getResource("/images/explosion.gif"));
  private static final ImageIcon LEVER_OFF_ICON = new ImageIcon(SettingsPanel.class.getResource("/images/lever_off.png"));
  private static final ImageIcon LEVER_ON_ICON = new ImageIcon(SettingsPanel.class.getResource("/images/lever_on.png"));

  private AppWindow appWindow;

  private final List<JTextField> hopperFields = new ArrayList<>();

  public JButton runButton;
  private JButton clearButton;
  private JButton testButton;
  
  private final Timer clearAnimationTimer = new Timer(2100, e -> clearButton.setIcon(TNT_ICON));

  public void setDevMode(boolean enabled) {
    testButton.setVisible(enabled);
  }

  /*
   * Reversal tab.
   *
   * bla bla bla
   */

  public ReversalPanel(AppWindow appWindow) {

    this.appWindow = appWindow;

    final int PADDING = 10;

    setLayout(new BorderLayout());
    setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

    add(new ScrollPane(createHopperGrid()));

    add(new ButtonPanel(), BorderLayout.SOUTH);
  }

  private JPanel createHopperGrid() {

    final int TOTAL_CELLS = 16;

    final int GAP_X = 3;
    final int GAP_Y = 6;

    final int PADDING = 40;

    JPanel grid = new JPanel(new GridBagLayout());
    grid.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    grid.setMaximumSize(new Dimension(650, 550));

    GridBagConstraints gbc = new GridBagConstraints();

    gbc.insets = new Insets(GAP_Y, GAP_X, GAP_Y, GAP_X);
    gbc.fill = GridBagConstraints.BOTH;
    gbc.weightx = 1.0;
    gbc.weighty = 1.0;
    gbc.anchor = GridBagConstraints.CENTER;

    for (int i = 0; i < TOTAL_CELLS; i++) {
      gbc.gridx = i % 4;
      gbc.gridy = i / 4;

      JPanel cell = new JPanel();
      cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
      JLabel label = new JLabel("Hopper " + (i + 1));
      label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
      JTextField field = new NumberField(4);
      field.setAlignmentX(JTextField.CENTER_ALIGNMENT);
      hopperFields.add(field);

      field.addKeyListener(new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent e) {
          int index = hopperFields.indexOf(field);
          if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {

            if (index < hopperFields.size() - 1) {
              hopperFields.get(index + 1).requestFocus();
            }

            e.consume();
          }
          if (e.getKeyCode() == KeyEvent.VK_LEFT && index > 0) {
            hopperFields.get(index - 1).requestFocus();
          }
          if (e.getKeyCode() == KeyEvent.VK_RIGHT && index < hopperFields.size() - 1) {
            hopperFields.get(index + 1).requestFocus();
          }
          if (e.getKeyCode() == KeyEvent.VK_UP && index >= 4) {
            hopperFields.get(index - 4).requestFocus();
          }
          if (e.getKeyCode() == KeyEvent.VK_DOWN && index < hopperFields.size() - 4) {
            hopperFields.get(index + 4).requestFocus();
          }
        }
      });

      cell.add(label);
      cell.add(Box.createVerticalStrut(5));
      cell.add(field);
      grid.add(cell, gbc);
    }

    JPanel wrapper = new JPanel();
    wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
    wrapper.add(grid);

    return wrapper;
  }

  public List<Integer> getReadings() {

    List<Integer> readings = new ArrayList<>();

    for (JTextField field : hopperFields) {
      readings.add(Integer.valueOf(field.getText().trim()));
    }

    return readings;
  }

  private class ButtonPanel extends JPanel {

    private ButtonPanel() {

      setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

      JPanel bottomPanel = new JPanel(new BorderLayout());

      JPanel buttonPanel = new JPanel();

      runButton = new JButton("Run");
      clearButton = new JButton("Clear");
      testButton = new JButton("?");

      runButton.setIcon(LEVER_OFF_ICON);
      runButton.setPressedIcon(LEVER_ON_ICON);

      clearButton.setIcon(TNT_ICON);

      testButton.setVisible(false);

      buttonPanel.add(runButton);
      buttonPanel.add(clearButton);

      JPanel testPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      testPanel.add(testButton);

      bottomPanel.add(buttonPanel, BorderLayout.EAST);
      bottomPanel.add(testPanel, BorderLayout.WEST);

      clearButton.addActionListener(e -> clearClicked());
      testButton.addActionListener(e -> testClicked());
      runButton.addActionListener(e -> appWindow.runClicked());

      add(Box.createVerticalStrut(5));
      add(new JSeparator());
      add(Box.createVerticalStrut(10));
      add(bottomPanel);
    }
  }

  private void clearClicked() {
	  
    clearAnimationTimer.stop();
	  
    clearButton.setIcon(TNT_ANIMATION);
    
    int response = JOptionPane.showConfirmDialog(
        SwingUtilities.getWindowAncestor(this),
        "Are you sure you want to clear all fields in this tab?",
        "Confirm Clear",
        JOptionPane.YES_NO_OPTION
    );

    if (response != JOptionPane.YES_OPTION) {
      clearButton.setIcon(TNT_ICON);
      return;
    }
    clearButton.setIcon(EXPLOSION_ANIMATION);

    for (JTextField field : hopperFields) {
      field.setText("");
    }

    appWindow.setStatus("Cleared");
    
    clearButton.setIcon(EXPLOSION_ANIMATION);
    clearAnimationTimer.restart();

  }

  private void testClicked() {

    int response = JOptionPane.showConfirmDialog(
        SwingUtilities.getWindowAncestor(this),
        "This will fill every cell with randomly generated values. Proceed?",
        "Confirm Reversal Autofill",
        JOptionPane.YES_NO_OPTION
    );
    if (response != JOptionPane.YES_OPTION) {
      return;
    }

    Random testRandom = new Random();

    for (JTextField field : hopperFields) {
      field.setText(Integer.toString(testRandom.nextInt(16)));
    }

  }
  
  public void updateTranslations() {
	  
  }
}
