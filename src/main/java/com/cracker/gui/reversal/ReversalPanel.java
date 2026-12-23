package com.cracker.gui.reversal;

import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.cracker.gui.components.ScrollPane;
import com.cracker.settings.ReversalSettings;
import com.cracker.exception.AppException;
import com.cracker.gui.components.BottomBar;

@SuppressWarnings("serial")
public class ReversalPanel extends JPanel {
	
  private static final int PADDING = 10;
  
  private final HopperHeader hopperHeader = new HopperHeader();
  private final HopperGrid hopperGrid = new HopperGrid();

  private final BottomBar bottomBar = new BottomBar();

  private final JButton testButton = new JButton("?");

  public void setDevMode(Boolean dev) {
    testButton.setVisible(dev);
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

    setLayout(new BorderLayout());
    setBorder(BorderFactory.createEmptyBorder(0, PADDING, PADDING, PADDING));
    
	bottomBar.setClearListener(hopperGrid::clear);
	bottomBar.setLeftComponent(new TestPanel());
	hopperHeader.setUseCoordsListener(hopperGrid::setUseCoordinates);
	
  	JPanel hopperReversalPanel = new JPanel(new BorderLayout());
  	hopperReversalPanel.setBorder(BorderFactory.createEmptyBorder(0, PADDING, PADDING, PADDING));
	hopperReversalPanel.add(hopperHeader, BorderLayout.NORTH);
	hopperReversalPanel.add(hopperGrid, BorderLayout.CENTER);

    add(new ScrollPane(hopperReversalPanel));
    add(bottomBar, BorderLayout.SOUTH);
  }
  
  private class TestPanel extends JPanel {
	  
	  private TestPanel() {
		  
		  setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
		  
		  testButton.setVisible(false);
		  testButton.addActionListener(e -> testClicked());
		  
		  add(testButton);
	  }
  }

  public List<Integer> generateReadings() throws AppException {
	  return hopperGrid.parseReadings();
  }
  
  public ReversalSettings generateSettings() throws AppException {
	  
	  return new ReversalSettings(
			  hopperHeader.getUseCoordinates(),
			  hopperHeader.getTileEntities(),
			  hopperGrid.parseCoordinates());
  }
  
  public void loadSettings(ReversalSettings settings) {

	  hopperHeader.loadSettings(settings.useCoordinates(), settings.tileEntities());
	  hopperGrid.loadCoordinates(settings.hopperCoordinates());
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
    
    hopperGrid.fillRandomly();
  }
  
  public void updateTranslations() {
	hopperHeader.updateTranslations();
	bottomBar.updateTranslations();
  }
}