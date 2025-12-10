package cs3354.wordle;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WordleFrame frame = new WordleFrame();
            frame.setVisible(true);
        });
    }
}
