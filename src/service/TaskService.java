package service;

import java.util.ArrayList;
import java.util.List;

import exception.FieldIssue;
import exception.NotFoundException;
import exception.ValidationException;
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
        validate(request);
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
        validate(request);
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

    private void validate(TaskRequest request) {
        List<FieldIssue> issues = new ArrayList<>();
        if (request.title == null || request.title.isBlank()) {
            issues.add(new FieldIssue("title", "must not be empty"));
        }
        if (request.description == null || request.description.isBlank()) {
            issues.add(new FieldIssue("description", "must not be empty"));
        }
        if (request.completed == null || (!request.completed.equals("true") && !request.completed.equals("false"))) {
            issues.add(new FieldIssue("completed", "must be exactly \"true\" or \"false\""));
        }
        if (request.dueDate != null && !request.dueDate.isBlank() && !DateHelper.isValidDate(request.dueDate)) {
            issues.add(new FieldIssue("dueDate", "must be a real date in YYYY-MM-DD format"));
        }
        if (request.priority != null && !request.priority.isBlank()) {
            try {
                Priority.valueOf(request.priority.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                issues.add(new FieldIssue("priority", "must be LOW, MEDIUM or HIGH"));
            }
        }
        if (!issues.isEmpty())
            throw new ValidationException(issues);
    }

}
