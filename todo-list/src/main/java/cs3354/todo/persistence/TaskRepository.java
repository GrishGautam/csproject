package cs3354.todo.persistence;

import cs3354.todo.model.Task;

import java.io.IOException;
import java.util.List;

public interface TaskRepository {
    List<Task> loadAll() throws IOException;
    void saveAll(List<Task> tasks) throws IOException;
}
