package service;

import java.util.ArrayList;
import java.util.List;

import event.TaskEventListener;
import exception.BadGatewayException;
import exception.FieldIssue;
import exception.NotFoundException;
import exception.ValidationException;
import model.Priority;
import model.Task;
import model.TaskQuery;
import model.TaskRequest;
import repository.TaskRepository;

public class TaskService {
    private final TaskRepository repository;
    private final List<TaskEventListener> listeners = new ArrayList<>();

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public void addListener(TaskEventListener listener) {
        listeners.add(listener);
    }

    public void removeListener(TaskEventListener listener) {
        listeners.remove(listener);
    }

    private void notify(String eventType, Task task) {
        for (TaskEventListener l : listeners) {
            l.onEvent(eventType, task);
        }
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
        Task saved = repository.save(task);
        notify("CREATED", saved);
        return saved;
    }

    public Task getTask(int id) {
        Task task = repository.findById(id);
        if (task == null) {
            throw new NotFoundException("Task " + id + " not found");
        }
        return task;
    }

    public List<Task> listTasks(TaskQuery query) {
        List<Task> all = repository.findAll();

        // Apply filters
        if (query.completed != null) {
            all = filter(all, new CompletedFilter(query.completed));
        }
        if (query.priority != null) {
            all = filter(all, new PriorityFilter(query.priority));
        }
        if (query.search != null && !query.search.isBlank()) {
            all = filter(all, new SearchFilter(query.search));
        }

        // Apply sort
        if (query.sortBy != null) {
            boolean asc = !"desc".equalsIgnoreCase(query.order);
            SortStrategy strategy;
            if ("dueDate".equalsIgnoreCase(query.sortBy)) {
                strategy = new DueDateSort(asc);
            } else {
                strategy = new CreatedAtSort(asc);
            }
            all.sort(strategy.comparator());
        }

        // Apply pagination
        int pageSize = query.pageSize > 0 ? query.pageSize : 10;
        int page = query.page > 0 ? query.page : 1;
        int start = (page - 1) * pageSize;
        if (start >= all.size()) {
            return new ArrayList<>();
        }
        int end = Math.min(start + pageSize, all.size());
        return all.subList(start, end);
    }

    public List<Task> listByPriority(String level) {
        try {
            Priority p = Priority.valueOf(level.trim().toUpperCase());
            return repository.findAll().stream()
                    .filter(t -> t.getPriority() == p)
                    .toList();
        } catch (IllegalArgumentException e) {
            throw new ValidationException("priority", "must be LOW, MEDIUM or HIGH");
        }
    }

    private List<Task> filter(List<Task> tasks, TaskFilter filter) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (filter.matches(t))
                result.add(t);
        }
        return result;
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
        Task saved = repository.save(updated);
        notify("UPDATED", saved);
        return saved;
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

    public void validate(TaskRequest request) {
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

    public Task createSubtask(int parentId, TaskRequest request) {
        Task parent = repository.findById(parentId);
        if (parent == null)
            throw new NotFoundException("Parent task " + parentId + " not found");
        if (parent.getParentId() != null)
            throw new ValidationException("parentId", "A subtask cannot have subtasks");
        validate(request);
        Task subtask = new Task.Builder()
                .title(request.title)
                .description(request.description)
                .completed(Boolean.parseBoolean(request.completed))
                .dueDate(request.dueDate)
                .priority(parsePriority(request.priority))
                .parentId(parentId)
                .build();
        Task saved = repository.save(subtask);
        notify("CREATED", saved);
        return saved;
    }

    public List<Task> listSubtasks(int parentId) {
        if (repository.findById(parentId) == null)
            throw new NotFoundException("Task " + parentId + " not found");
        return repository.findByParentId(parentId);
    }

    public List<Task> breakDownTask(int id, String idempotencyKey) {
        Task parent = repository.findById(id);
        if (parent == null)
            throw new NotFoundException("Task " + id + " not found");
        if (parent.getParentId() != null)
            throw new ValidationException("id", "A subtask cannot be broken down");

        BreakdownStrategy strategy = BreakdownStrategyFactory.getStrategy();
        List<TaskRequest> subtaskRequests = strategy.breakdown(parent, DateHelper.today());

        List<Task> created = new ArrayList<>();
        try {
            for (TaskRequest r : subtaskRequests) {
                validate(r);
                Task subtask = new Task.Builder()
                        .title(r.title)
                        .description(r.description)
                        .completed(Boolean.parseBoolean(r.completed))
                        .dueDate(r.dueDate)
                        .priority(parsePriority(r.priority))
                        .parentId(id)
                        .build();
                Task saved = repository.save(subtask);
                notify("CREATED", saved);
                created.add(saved);
            }
        } catch (ValidationException e) {
            for (Task t : created) {
                repository.delete(t.getId());
                notify("DELETED", t);
            }
            throw new BadGatewayException("Model output failed validation", e.getIssues());
        }
        return created;
    }

    public void deleteTask(int id) {
        Task deleted = repository.findById(id);
        if (deleted == null) {
            throw new NotFoundException("Task " + id + " not found");
        }
        List<Task> subtasks = repository.findByParentId(id);
        for (Task t : subtasks) {
            notify("DELETED", t);
        }
        repository.deleteSubtasks(id);
        repository.delete(id);
        notify("DELETED", deleted);
    }
}
