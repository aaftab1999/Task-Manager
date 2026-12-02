package service;

import java.util.List;

import exception.NotFoundException;
import model.Priority;
import model.Task;
import model.TaskRequest;
import repository.TaskRepository;

public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task createTask(TaskRequest request) {
        Task task = new Task.Builder()
                .title(request.title)
                .description(request.description)
                .completed(Boolean.parseBoolean(request.completed))
                .dueDate(request.dueDate)
                .priority(parsePriority(request.priority))
                .build();
        return repository.save(task);
    }

    public Task getTask(int id) {
        Task task = repository.findById(id);
        if (task == null) {
            throw new NotFoundException("Task " + id + " not found");
        }
        return task;
    }

    public List<Task> listTasks() {
        return repository.findAll();
    }

    public Task updateTask(int id, TaskRequest request) {
        Task existing = repository.findById(id);
        if (existing == null) {
            throw new NotFoundException("Task " + id + " not found");
        }
        Task updated = new Task.Builder()
                .id(id)
                .title(request.title)
                .description(request.description)
                .completed(Boolean.parseBoolean(request.completed))
                .dueDate(request.dueDate)
                .priority(parsePriority(request.priority))
                .parentId(existing.getParentId())
                .createdAt(existing.getCreatedAt())
                .build();
        return repository.save(updated);
    }

    public void deleteTask(int id) {
        Task existing = repository.findById(id);
        if (existing == null) {
            throw new NotFoundException("Task " + id + " not found");
        }
        repository.delete(id);
    }

    private Priority parsePriority(String value) {
        if (value == null || value.isBlank()) {
            return Priority.MEDIUM;
        }
        try {
            return Priority.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Priority.MEDIUM;
        }
    }

}
