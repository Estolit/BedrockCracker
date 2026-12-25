package com.cracker.gui.components;

import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

@SuppressWarnings("serial")
public class ScrollPane extends JScrollPane {

	private Point dragStart;
	private int verticalStart;
	private int horizontalStart;

	private final MouseAdapter dragListener = new MouseAdapter() {
		@Override
		public void mousePressed(MouseEvent event) {
			if (event.getButton() != MouseEvent.BUTTON1) {
				return;
			}

			dragStart = SwingUtilities.convertPoint(
					event.getComponent(), event.getPoint(), getViewport());
			verticalStart = getVerticalScrollBar().getValue();
			horizontalStart = getHorizontalScrollBar().getValue();
		}

		@Override
		public void mouseDragged(MouseEvent event) {
			if (dragStart == null) {
				return;
			}

			Point current = SwingUtilities.convertPoint(
					event.getComponent(), event.getPoint(), getViewport());
			int deltaX = current.x - dragStart.x;
			int deltaY = current.y - dragStart.y;

			if (Math.abs(deltaY) > Math.abs(deltaX)) {
				getVerticalScrollBar().setValue(verticalStart - deltaY);
			} else {
				getHorizontalScrollBar().setValue(horizontalStart - deltaX);
			}
		}

		@Override
		public void mouseReleased(MouseEvent event) {
			dragStart = null;
		}
	};

	public ScrollPane(JPanel panel) {

		setBorder(BorderFactory.createEmptyBorder());
		setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
		getVerticalScrollBar().setUnitIncrement(16);
		getHorizontalScrollBar().setUnitIncrement(16);
		
		JPanel contentPanel = new JPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		contentPanel.add(panel);

		setViewportView(contentPanel);
		installDragListener(contentPanel);
	}

	private void installDragListener(Component component) {
		component.addMouseListener(dragListener);
		component.addMouseMotionListener(dragListener);

		if (component instanceof Container container) {
			for (Component child : container.getComponents()) {
				installDragListener(child);
			}
		}
	}
}
