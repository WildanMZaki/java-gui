package pos;

import pos.view.MainFrame;

import javax.swing.*;

public class PointOfSales {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }

        System.out.println("Starting POIN Off-Sales...");

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
