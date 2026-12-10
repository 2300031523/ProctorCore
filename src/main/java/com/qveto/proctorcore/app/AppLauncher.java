package com.qveto.proctorcore.app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class AppLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Use native OS look-and-feel so buttons and tables look clean
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback to default Swing Metal look-and-feel if unavailable
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}