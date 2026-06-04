package com.cracker;

import javax.swing.SwingUtilities;

import com.cracker.gui.GUI;

public class App {

    public static void main(String[] args) {
    	
        SwingUtilities.invokeLater(() -> new GUI().show());
    }
}