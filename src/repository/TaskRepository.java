package repository;

import java.util.List;

import model.Task;

public interface TaskRepository {
    Task save(Task task);

    Task findById(int id);

    List<Task> findAll();

    void delete(int id);

    List<Task> findByParentId(int parentId);

    void deleteSubtasks(int parentId);
}
