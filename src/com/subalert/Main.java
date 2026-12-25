package com.subalert;

import com.subalert.ui.MainFrame;
import javax.swing.SwingUtilities;

/**
 * Entry point for the Smart Subscription Alert application.
 * Initializes and displays the main Swing window on the Event Dispatch Thread.
 */
public class Main {

    /**
     * Starts the application by scheduling the creation and display of
     * {@link MainFrame} on Swing's Event Dispatch Thread (EDT).
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        // Ensure all Swing UI creation runs safely on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}


