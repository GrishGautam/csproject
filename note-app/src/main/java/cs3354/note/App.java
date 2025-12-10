package cs3354.note;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            NoteFrame frame = new NoteFrame();
            frame.setVisible(true);
        });
    }
}
