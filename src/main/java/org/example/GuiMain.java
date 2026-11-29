package org.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class GuiMain {
    public static void main(String[] args) {
        try {
            // Түстер барлық ОЖ-де бірдей көрінуі үшін cross-platform (Metal) тақырыбы
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        AppStyle.installGlobal();
        SwingUtilities.invokeLater(() -> new Dashboard().setVisible(true));
    }
}