package com.cracker.gui.dialog;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.cracker.gui.AppWindow;
import com.cracker.translation.MessageKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;

@SuppressWarnings("serial")
public class ProfileCreationDialog extends JPanel {

	private static final int PADDING = 15;
	private static final int GAP = 10;

	private final JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
	private final JPanel messagePanel = new JPanel();
	private final JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

	private JLabel titleLabel = new JLabel();
	private JTextArea messageArea = new JTextArea();
	private JTextField nameField = new JTextField();
	private final JButton saveButton = new JButton();
	
	private String response;
	
	public ProfileCreationDialog() {

		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

		titleLabel.setText(Translations.INSTANCE.get(MessageKey.PROFILE_NAME));
		//titleLabel.setIcon();
		messageArea.setText(Translations.INSTANCE.get(MessageKey.PROFILE_EXPLANATION));
		saveButton.setText(Translations.INSTANCE.get(MessageKey.SAVE));

		titleLabel.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE + 4));
		messageArea.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));
		saveButton.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));
		nameField.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));
		
		headerPanel.setOpaque(false);
		messagePanel.setOpaque(false);
		buttonPanel.setOpaque(false);
		
		headerPanel.add(titleLabel, BorderLayout.CENTER);
		headerPanel.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));

		messageArea.setEditable(false);
		messageArea.setFocusable(false);
		messageArea.setOpaque(false);
		messageArea.setLineWrap(true);
		messageArea.setWrapStyleWord(true);
		messageArea.setMargin(new Insets(0, 0, 0, 0));
		messageArea.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
		
		nameField.addKeyListener(new KeyAdapter() {
	        @Override
	        public void keyPressed(KeyEvent e) {
	        	if (e.getKeyCode() == KeyEvent.VK_ENTER) save();
			}
		});
		
		messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
		messagePanel.add(new JSeparator());
		messagePanel.add(messageArea);
		messagePanel.add(nameField);
		messagePanel.add(new JSeparator());

		saveButton.addActionListener(e -> save());
		
		buttonPanel.add(saveButton);
		
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));

		add(headerPanel, BorderLayout.NORTH);
		add(messagePanel, BorderLayout.CENTER);
		add(buttonPanel, BorderLayout.SOUTH);
	}
	
	private void save() {
		response = nameField.getText();
		
		Window window = SwingUtilities.getWindowAncestor(this);
		
		if (window != null) window.dispose();
	}

	public static String display() {

		Window owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
		
		JDialog dialog = new JDialog(
			owner,
			Translations.INSTANCE.get(OperationKey.SAVE_PROFILE),
			JDialog.ModalityType.APPLICATION_MODAL
		);

		dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		dialog.setResizable(false);

		ProfileCreationDialog panel = new ProfileCreationDialog();

		dialog.setContentPane(panel);
		dialog.pack();
		dialog.setLocationRelativeTo(owner);
		dialog.setVisible(true);
		
		return panel.response;
	}
}