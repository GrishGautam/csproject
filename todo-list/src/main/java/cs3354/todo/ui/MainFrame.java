package cs3354.todo.ui;

import cs3354.todo.model.Task;
import cs3354.todo.persistence.TaskRepository;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private final TaskRepository repository;
    private final List<Task> tasks = new ArrayList<>();
    private TaskTableModel tableModel;
    private JTable taskTable;
    private int nextId = 1;

    public MainFrame(TaskRepository repository) {
        super("CS3354 ToDo List");
        this.repository = repository;

        loadTasks();
        initComponents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);
    }

    private void loadTasks() {
        try {
            tasks.clear();
            tasks.addAll(repository.loadAll());
            for (Task t : tasks) {
                if (t.getId() >= nextId) {
                    nextId = t.getId() + 1;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not load tasks: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        tableModel = new TaskTableModel(tasks);
        taskTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(taskTable);

        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton completeButton = new JButton("Mark Completed");

        addButton.addActionListener(e -> onAdd());
        editButton.addActionListener(e -> onEdit());
        deleteButton.addActionListener(e -> onDelete());
        completeButton.addActionListener(e -> onMarkCompleted());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(completeButton);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);
    }

    private void onAdd() {
        String title = JOptionPane.showInputDialog(this, "Task title:");
        if (title == null || title.isBlank()) return;

        String description = JOptionPane.showInputDialog(this, "Description (optional):");
        String dueDateStr = JOptionPane.showInputDialog(this, "Due date (YYYY-MM-DD) or leave blank:");
        LocalDate dueDate = null;
        if (dueDateStr != null && !dueDateStr.isBlank()) {
            try {
                dueDate = LocalDate.parse(dueDateStr.trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format, ignoring due date.");
            }
        }

        Task task = new Task(nextId++, title.trim(), description, dueDate);
        tasks.add(task);
        tableModel.refresh();
        saveTasks();
    }

    private void onEdit() {
        int selected = taskTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a task to edit.");
            return;
        }

        Task task = tableModel.getTaskAt(selected);
        String newTitle = JOptionPane.showInputDialog(this, "New title:", task.getTitle());
        if (newTitle == null || newTitle.isBlank()) return;

        String newDesc = JOptionPane.showInputDialog(this, "New description:", task.getDescription());
        String newDueStr = JOptionPane.showInputDialog(this,
                "New due date (YYYY-MM-DD) or blank:",
                task.getDueDate() == null ? "" : task.getDueDate().toString());

        task.setTitle(newTitle.trim());
        task.setDescription(newDesc);

        if (newDueStr != null && !newDueStr.isBlank()) {
            try {
                task.setDueDate(LocalDate.parse(newDueStr.trim()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date, keeping old date.");
            }
        } else {
            task.setDueDate(null);
        }

        tableModel.refresh();
        saveTasks();
    }

    private void onDelete() {
        int selected = taskTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a task to delete.");
            return;
        }
        Task task = tableModel.getTaskAt(selected);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete task \"" + task.getTitle() + "\"?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tasks.remove(task);
            tableModel.refresh();
            saveTasks();
        }
    }

    private void onMarkCompleted() {
        int selected = taskTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a task.");
            return;
        }
        Task task = tableModel.getTaskAt(selected);
        task.setCompleted(true);
        tableModel.refresh();
        saveTasks();
    }

    private void saveTasks() {
        try {
            repository.saveAll(tasks);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not save tasks: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
