package com.disastermanagement;

import javax.swing.*;

public class DisasterManagementApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new DisasterManagementUI().setVisible(true);
        });
    }
}
