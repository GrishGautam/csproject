package cs3354.todo.persistence;

import cs3354.todo.model.Task;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileTaskRepository implements TaskRepository {

    private final Path filePath;
    private static final String DELIMITER = "\\|";
    private static final String JOIN_DELIMITER = "|";

    public FileTaskRepository(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    @Override
    public List<Task> loadAll() throws IOException {
        List<Task> tasks = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return tasks;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(DELIMITER, -1);
                if (parts.length < 5) continue;
                int id = Integer.parseInt(parts[0]);
                String title = parts[1];
                String description = parts[2];
                LocalDate dueDate = parts[3].isEmpty() ? null : LocalDate.parse(parts[3]);
                boolean completed = Boolean.parseBoolean(parts[4]);
                tasks.add(new Task(id, title, description, dueDate, completed));
            }
        }
        return tasks;
    }

    @Override
    public void saveAll(List<Task> tasks) throws IOException {
        if (!Files.exists(filePath)) {
            Files.createFile(filePath);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            for (Task t : tasks) {
                String due = (t.getDueDate() == null) ? "" : t.getDueDate().toString();
                String line = t.getId() + JOIN_DELIMITER +
                        escape(t.getTitle()) + JOIN_DELIMITER +
                        escape(t.getDescription()) + JOIN_DELIMITER +
                        due + JOIN_DELIMITER +
                        t.isCompleted();
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace(JOIN_DELIMITER, " ");
    }
}
