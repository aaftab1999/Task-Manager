package repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Task;

public class InMemoryTaskRepository implements TaskRepository {
    private static InMemoryTaskRepository instance;
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId = 1;

    private InMemoryTaskRepository() {
    }

    public static InMemoryTaskRepository getInstance() {
        if (instance == null) {
            instance = new InMemoryTaskRepository();
        }
        return instance;
    }

    @Override
    public Task save(Task task) {
        int id = task.getId();
        if (id == 0) {
            id = nextId++;
            task = new Task.Builder()
                    .id(id)
                    .title(task.getTitle())
                    .description(task.getDescription())
                    .completed(task.isCompleted())
                    .dueDate(task.getDueDate())
                    .priority(task.getPriority())
                    .parentId(task.getParentId())
                    .createdAt(task.getCreatedAt())
                    .build();
        }
        tasks.put(id, task);
        return task;
    }

    @Override
    public Task findById(int id) {
        return tasks.get(id);
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public void delete(int id) {
        tasks.remove(id);
    }

    @Override
    public List<Task> findByParentId(int parentId) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks.values()) {
            Integer pid = t.getParentId();
            if (pid != null && pid.equals(parentId)) {
                result.add(t);
            }
        }
        return result;
    }

    @Override
    public void deleteSubtasks(int parentId) {
        List<Task> subs = findByParentId(parentId);
        for (Task t : subs) {
            tasks.remove(t.getId());
        }
    }

}
