package com.cracker.gui.reversal;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.cracker.gui.components.ScrollPane;
import com.cracker.manipulation.Reversal;
import com.cracker.minecraft.BlockPos;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.exception.AppException;
import com.cracker.gui.components.BottomBar;

@SuppressWarnings("serial")
public class ReversalPanel extends JPanel {
	
  private static final int PADDING = 10;
  
  private final HopperHeader hopperHeader = new HopperHeader();
  private final HopperGrid hopperGrid = new HopperGrid();

  private final BottomBar bottomBar = new BottomBar();

  private final JButton testButton = new JButton("?");
  
  private static MinecraftVersion version;
  
  public static void setVersion(MinecraftVersion v) {
	version = v;
  }

  public void setDevMode(Boolean enabled) {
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
	  List<Integer> readings = hopperGrid.parseReadings();
	  	
	  if(!hopperGrid.useCoordinates()) return readings;
	  	
	  List<BlockPos> coordinates = new ArrayList<>();
	  for (BlockPos pos : hopperGrid.parseCoordinates()) {
	  	  int x = (pos.x < 0) ? pos.x - 1 : pos.x;
	  	  int z = (pos.z < 0) ? pos.z - 1 : pos.z;
				
		  int localX = x & (Minecraft.CHUNK_SIDE_LENGTH - 1);
		  int localZ = z & (Minecraft.CHUNK_SIDE_LENGTH - 1);
		  
		  BlockPos position = version == MinecraftVersion.v1_8_to_1_8_9 ? new BlockPos(pos.x, pos.y, pos.z) : new BlockPos(localX, pos.y, localZ);
		  position.setVersion(version);
		  
		  coordinates.add(position);
	  }
	  	
	  int tripleCount = (hopperHeader.getTileEntities() + 2) / 3;
	
	  int nextPowerOf2 = tripleCount <= 1 ? 1 : Integer.highestOneBit(tripleCount - 1) << 1;
	
	  int capacity = Math.max(16, nextPowerOf2 << 2);
	  	
      Map<BlockPos, Integer> map = new HashMap<>(capacity);
	  	
      for (int i = 0; i < Reversal.HOPPERS; i++) {
          map.put(coordinates.get(i), readings.get(i));
      }
	      
	  System.out.println(map.values());
	  System.out.println(capacity);
	
	  return new ArrayList<>(map.values());
  }
  
  public List<BlockPos> generateCoordinates() throws AppException {
	  
	  return hopperGrid.parseCoordinates();
  }
  
  public void loadCoordinates(List<BlockPos> coordinates) {
  	
	  hopperGrid.loadCoordinates(coordinates);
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