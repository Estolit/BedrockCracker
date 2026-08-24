package com.cracker.gui.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.cracker.gui.AppWindow;
import com.cracker.translation.MessageKey;
import com.cracker.translation.Translations;

@SuppressWarnings("serial")
public class InfoDialog extends JPanel {
	
	public enum Type {
		SUCCESS("OptionPane.informationIcon"),
		CONFIRMATION("OptionPane.warningIcon"),
		ERROR("OptionPane.errorIcon");
		
		private String key;
		
		private Type(String key) {
			this.key = key;
		}
		
		public String key() {
			return key;
		}
	}

	private static final int PADDING = 15;
	private static final int GAP = 10;

	private final JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
	private final JPanel messagePanel = new JPanel();
	private final JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

	private JLabel titleLabel = new JLabel();
	private JTextArea messageArea = new JTextArea();
	private final JButton acceptButton = new JButton();
	private final JButton cancelButton = new JButton();
	
	private boolean confirmation;

	public InfoDialog(String title, String message, Type type) {

		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

		titleLabel.setText(title);
		titleLabel.setIcon(UIManager.getIcon(type.key()));
		messageArea.setText(message);
		acceptButton.setText(Translations.INSTANCE.get(MessageKey.ACCEPT));
		cancelButton.setText(Translations.INSTANCE.get(MessageKey.CANCEL));

		titleLabel.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE + 4));
		messageArea.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));
		acceptButton.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));
		cancelButton.setFont(AppWindow.MINECRAFT_FONT.deriveFont(AppWindow.BASE_FONT_SIZE));
		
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

		messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
		messagePanel.add(new JSeparator());
		messagePanel.add(messageArea);
		messagePanel.add(new JSeparator());

		acceptButton.addActionListener(e -> {
			confirmation = true;
			
			Window window = SwingUtilities.getWindowAncestor(this);
			
			if (window != null) window.dispose();
		});
		
		cancelButton.addActionListener(e -> {
			confirmation = false;
			
			Window window = SwingUtilities.getWindowAncestor(this);
			
			if (window != null) window.dispose();
		});
		
		buttonPanel.add(acceptButton);
		if (type.equals(Type.CONFIRMATION)) buttonPanel.add(cancelButton);
		
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));

		add(headerPanel, BorderLayout.NORTH);
		add(messagePanel, BorderLayout.CENTER);
		add(buttonPanel, BorderLayout.SOUTH);
	}

	@Override
	public Dimension getPreferredSize() {

		final int minWidth = 400;
		final int maxWidth = 600;

		Insets insets = this.getInsets();

		FontMetrics metrics = messageArea.getFontMetrics(messageArea.getFont());

		int messageNaturalWidth = 0;
		String messageText = messageArea.getText();

		for (String line : messageText.split("\n", -1)) {
			messageNaturalWidth = Math.max(messageNaturalWidth, metrics.stringWidth(line));
		}

		int naturalWidth = insets.left + insets.right + messageNaturalWidth;
		
		int width = Math.max(minWidth, Math.min(naturalWidth, maxWidth));

		int availableTextWidth = width - insets.left - insets.right;
		
		messageArea.setSize(availableTextWidth, Integer.MAX_VALUE);

		Dimension headerSize = headerPanel.getPreferredSize();
		Dimension messageSize = messagePanel.getPreferredSize();
		Dimension buttonSize = buttonPanel.getPreferredSize();

		int height = insets.top + insets.bottom + headerSize.height + messageSize.height + buttonSize.height;

		return new Dimension(width, height);
	}

	public static boolean display(String operation, String title, String message, Type type) {

		Window owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
		
		JDialog dialog = new JDialog(
			owner,
			operation,
			JDialog.ModalityType.APPLICATION_MODAL
		);

		dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		dialog.setResizable(false);

		InfoDialog panel = new InfoDialog(title, message, type);

		dialog.setContentPane(panel);
		dialog.pack();
		dialog.setLocationRelativeTo(owner);
		dialog.setVisible(true);
		
		return panel.confirmation;
	}
}