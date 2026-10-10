package com.cracker.gui.components;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("serial")
public class AnimatedCardPanel extends JPanel {

    private final List<Component> cards = new ArrayList<>();
    private int currentIndex = 0;

    private Component currentCard;
    private Component nextCard;

    private Timer animationTimer;
    private long animationStart;

    private static final int ANIMATION_DURATION = 200;

    public AnimatedCardPanel() {
        setLayout(null);
        setOpaque(false);
    }
    
    public int getCurrentIndex() {
    	return currentIndex;
    }
    
    public int getTotalCards() {
    	return cards.size();
    }

    public void addCard(Component card) {
        cards.add(card);
        add(card);

        if (cards.size() == 1) {
            currentCard = card;
            card.setVisible(true);
        } else {
            card.setVisible(false);
        }

        revalidate();
        repaint();
    }

    public void next() {
        if (cards.size() <= 1 || currentIndex >= cards.size() - 1) return;

        animateTo(currentIndex + 1, -1);
    }

    public void previous() {
        if (cards.size() <= 1 || currentIndex <= 0) return;

        animateTo(currentIndex - 1, 1);
    }

    private void animateTo(int newIndex, int direction) {
        if (animationTimer != null && animationTimer.isRunning()) return;

        this.nextCard = cards.get(newIndex);

        int width = getWidth();
        int startX = direction == -1 ? width : -width;

        nextCard.setBounds(startX, 0, width, getHeight());
        
        currentIndex = newIndex;

        animationStart = System.currentTimeMillis();

        animationTimer = new Timer(15, e -> {
            long elapsed = System.currentTimeMillis() - animationStart;

            double progress = Math.min(1.0, (double) elapsed / ANIMATION_DURATION);

            double eased = easeInOut(progress);

            int panelWidth = getWidth();

            int currentX = direction == -1 ? (int) (-panelWidth * eased) : (int) (panelWidth * eased);

            int nextX = direction == -1 ? (int) (panelWidth * (1 - eased)) : (int) (-panelWidth * (1 - eased));

            currentCard.setBounds(currentX, 0, panelWidth, getHeight());

            nextCard.setBounds(nextX, 0, panelWidth, getHeight());

            repaint();

            if (progress >= 1.0) {
                animationTimer.stop();

                currentCard.setVisible(false);

                currentCard = nextCard;
                nextCard = null;

                currentCard.setVisible(true);

                currentCard.setBounds(0, 0, getWidth(), getHeight());

                revalidate();
                repaint();
            }
        });

        animationTimer.start();
    }

    private double easeInOut(double t) {
        return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
    }

    @Override
    public void doLayout() {
        if (currentCard != null &&
            (animationTimer == null || !animationTimer.isRunning())) {

            currentCard.setBounds(0, 0, getWidth(), getHeight());
        }
    }
}