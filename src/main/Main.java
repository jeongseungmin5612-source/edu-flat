package main;

import view.MainFrame;
import javax.swing.SwingUtilities;

/**
 * 에듀 플랫(Edu Flat) 애플리케이션의 진입점
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}
