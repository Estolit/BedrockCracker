package com.cracker.gui.components;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.function.Consumer;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.Timer;

import com.cracker.gui.dialog.InfoDialog;
import com.cracker.translation.MessageKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;

@SuppressWarnings("serial")
public class BottomBar extends JPanel {
	
	private static final ImageIcon TNT_ICON = new ImageIcon(BottomBar.class.getResource("/images/tnt.png"));
	private static final ImageIcon TNT_ANIMATION = new ImageIcon(BottomBar.class.getResource("/images/tnt.gif"));
	private static final ImageIcon EXPLOSION_ANIMATION = new ImageIcon(BottomBar.class.getResource("/images/explosion.gif"));
	private static final ImageIcon LEVER_OFF_ICON = new ImageIcon(BottomBar.class.getResource("/images/lever_off.png"));
	private static final ImageIcon LEVER_ON_ICON = new ImageIcon(BottomBar.class.getResource("/images/lever_on.png"));
	
	private final JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
	
	private final JButton runButton = new JButton();
	private final JButton clearButton = new JButton();
	
	private final Timer clearAnimationTimer = new Timer(2100, e -> clearButton.setIcon(TNT_ICON));
	
	private Runnable runListener;
	private Runnable clearListener;
	private Consumer<String> statusListener;
	
	public void setRunListener(Runnable listener) {
	  runListener = listener;
	}
	
	public void setClearListener(Runnable listener) {
      clearListener = listener;
	}
	
    public void setStatusListener(Consumer<String> listener) {
	  statusListener = listener;
    }

    public BottomBar() {

      clearAnimationTimer.setRepeats(false);

      setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

      JPanel bottomPanel = new JPanel(new BorderLayout());

      bottomPanel.add(new ButtonPanel(), BorderLayout.EAST);
      bottomPanel.add(leftPanel, BorderLayout.WEST);

      add(Box.createVerticalStrut(5));
      add(new JSeparator());
      add(Box.createVerticalStrut(10));
      add(bottomPanel);
    }
    
    private class ButtonPanel extends JPanel {
    	
      private ButtonPanel() {
    	  
    	initButtons();
    	  
    	setLayout(new FlowLayout(FlowLayout.RIGHT, 5, 0));
    	  
    	add(runButton);
    	add(clearButton);
      }
      
      private void initButtons() {
    	  
        runButton.setIcon(LEVER_OFF_ICON);
        runButton.setPressedIcon(LEVER_ON_ICON);

        clearButton.setIcon(TNT_ICON);
        
        clearButton.addActionListener(e -> clearClicked());
        runButton.addActionListener(e -> runListener.run());
      }
    }
    
    public void setLeftComponent(Component component) {
    
      leftPanel.removeAll();
      leftPanel.add(component);
      
      revalidate();
      repaint();
    }
    
	private void clearClicked() {
		  
      clearAnimationTimer.stop();
  
      clearButton.setIcon(TNT_ANIMATION);
    
	  boolean confirmation = InfoDialog.display(
	    Translations.INSTANCE.get(OperationKey.CLEAR_FIELDS),
	    Translations.INSTANCE.get(OperationKey.CLEAR_FIELDS.confirmationKey()),
	    Translations.INSTANCE.get(OperationKey.CLEAR_FIELDS.confirmationMessageKey()),
	    InfoDialog.Type.CONFIRMATION
	  );
	  
      if (!confirmation) {
        clearButton.setIcon(TNT_ICON);
        return;
      }
      clearButton.setIcon(EXPLOSION_ANIMATION);
    
      clearListener.run();
      statusListener.accept("Cleared");
    
      clearButton.setIcon(EXPLOSION_ANIMATION);
      clearAnimationTimer.restart();
    }
	
	public void updateTranslations() {
      runButton.setText(Translations.INSTANCE.get(MessageKey.RUN));
	  clearButton.setText(Translations.INSTANCE.get(MessageKey.CLEAR));
	}
  }