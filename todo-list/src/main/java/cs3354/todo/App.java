package cs3354.todo;

import cs3354.todo.persistence.FileTaskRepository;
import cs3354.todo.persistence.TaskRepository;
import cs3354.todo.ui.MainFrame;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TaskRepository repo = new FileTaskRepository("tasks.txt");
            MainFrame mainFrame = new MainFrame(repo);
            mainFrame.setVisible(true);
        });
    }
}
