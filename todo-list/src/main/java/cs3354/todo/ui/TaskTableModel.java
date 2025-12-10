package cs3354.todo.ui;

import cs3354.todo.model.Task;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaskTableModel extends AbstractTableModel {

    private final String[] columnNames = { "ID", "Title", "Due Date", "Completed" };
    private final List<Task> tasks;
    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

    public TaskTableModel(List<Task> tasks) {
        this.tasks = tasks;
    }

    @Override
    public int getRowCount() { return tasks.size(); }

    @Override
    public int getColumnCount() { return columnNames.length; }

    @Override
    public String getColumnName(int column) { return columnNames[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Task task = tasks.get(rowIndex);
        switch (columnIndex) {
            case 0: return task.getId();
            case 1: return task.getTitle();
            case 2: return task.getDueDate() == null ? "" : formatter.format(task.getDueDate());
            case 3: return task.isCompleted() ? "Yes" : "No";
            default: return null;
        }
    }

    public Task getTaskAt(int row) { return tasks.get(row); }

    public void refresh() { fireTableDataChanged(); }
}
