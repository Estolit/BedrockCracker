package com.cracker.gui.reversal;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.cracker.gui.components.ScrollPane;
import com.cracker.gui.components.BottomBar;
import com.cracker.gui.components.NumberField;

@SuppressWarnings("serial")
public class ReversalPanel extends JPanel {
  
  BottomBar bottomBar = new BottomBar();

  private final List<JTextField> hopperFields = new ArrayList<>();

  private JButton testButton = new JButton("?");
  
  Random testRandom = new Random();

  public void setDevMode(boolean enabled) {
    testButton.setVisible(enabled);
  }

  public void setRunListener(Runnable listener) {
    bottomBar.setRunListener(listener);
  }
  
  public void setStatusListener(Consumer<String> listener) {
	bottomBar.setStatusListener(listener);
  }

  /*
   * Reversal tab.
   *
   * bla bla bla
   */

  public ReversalPanel() {

    final int PADDING = 10;

    setLayout(new BorderLayout());
    setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    
	bottomBar.setClearListener(this::clear);
	bottomBar.setLeftComponent(new TestPanel());

    add(new ScrollPane(createHopperGrid()));
    add(bottomBar, BorderLayout.SOUTH);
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
  
  private class TestPanel extends JPanel {
	  
	  private TestPanel() {
		  
		  setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
		  
		  testButton.setVisible(false);
		  testButton.addActionListener(e -> testClicked());
		  
		  add(testButton);
	  }
  }

  private void clear() {

    for (JTextField field : hopperFields) {
      field.setText("");
    }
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

    for (JTextField field : hopperFields) {
      field.setText(Integer.toString(testRandom.nextInt(16)));
    }

  }
  
  public void updateTranslations() {
	bottomBar.updateTranslations();
  }
}
