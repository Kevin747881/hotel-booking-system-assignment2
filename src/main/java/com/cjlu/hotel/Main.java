package com.cjlu.hotel;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The cross-platform Swing look and feel remains usable.
            }
            ApplicationContext context = ApplicationContext.create();
            new LoginFrame(context).setVisible(true);
        });
    }
}
