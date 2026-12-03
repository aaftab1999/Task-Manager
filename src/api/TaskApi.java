package api;

import exception.ApiException;
import exception.BadGatewayException;
import exception.ConflictException;
import exception.ServiceUnavailableException;
import exception.ValidationException;
import model.ParsedTask;
import model.Task;
import model.TaskQuery;
import model.TaskRequest;
import parser.ParserFactory;
import parser.TaskParser;
import repository.IdempotencyStore;
import service.DateHelper;
import service.TaskService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TaskApi {
    private final TaskService service;

    private TaskParser parser;

    public TaskApi(TaskService service) {
        this.service = service;
    }

    public TaskApi(TaskService service, TaskParser parser) {
        this.service = service;
        this.parser = parser;
    }

    public ApiResponse createTask(TaskRequest request, String idempotencyKey) {
        try {
            String fingerprint = IdempotencyStore.fingerprintOfCreateTask(request);
            if (idempotencyKey != null) {
                IdempotencyStore.Record seen = IdempotencyStore.getInstance().find(idempotencyKey);
                if (seen != null) {
                    if (seen.fingerprint.equals(fingerprint)) {
                        return seen.response;
                    }
                    throw new ConflictException("Idempotency key reused with a different request");
                }
            }
            ApiResponse response = doCreateTask(request);
            if (idempotencyKey != null) {
                IdempotencyStore.getInstance().save(idempotencyKey, fingerprint, response);
            }
            return response;
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    private ApiResponse doCreateTask(TaskRequest request) {
        Task task = service.createTask(request);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("task", task.toMap());
        return new ApiResponse(201, body);
    }

    public ApiResponse getTask(int id) {
        try {
            Task task = service.getTask(id);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("task", task.toMap());
            return new ApiResponse(200, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public ApiResponse listTasks(TaskQuery query) {
        try {
            List<Map<String, Object>> taskMaps = new ArrayList<>();
            for (Task t : service.listTasks(query)) {
                taskMaps.add(t.toMap());
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("tasks", taskMaps);
            return new ApiResponse(200, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public ApiResponse listByPriority(String level) {
        try {
            List<Map<String, Object>> taskMaps = new ArrayList<>();
            for (Task t : service.listByPriority(level)) {
                taskMaps.add(t.toMap());
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("tasks", taskMaps);
            return new ApiResponse(200, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public ApiResponse updateTask(int id, TaskRequest request) {
        try {
            Task task = service.updateTask(id, request);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("task", task.toMap());
            return new ApiResponse(200, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public ApiResponse deleteTask(int id) {
        try {
            service.deleteTask(id);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("message", "deleted");
            return new ApiResponse(200, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public ApiResponse createTaskFromText(String text, String idempotencyKey) {
        try {
            String fingerprint = IdempotencyStore.fingerprintOfCreateTaskFromText(text);
            if (idempotencyKey != null) {
                IdempotencyStore.Record seen = IdempotencyStore.getInstance().find(idempotencyKey);
                if (seen != null) {
                    if (seen.fingerprint.equals(fingerprint)) {
                        return seen.response;
                    }
                    throw new ConflictException("Idempotency key reused with a different request");
                }
            }
            TaskParser p = this.parser != null ? this.parser : ParserFactory.getLlmParser();
            String today = DateHelper.today();
            ParsedTask parsed = p.parse(text, today);
            TaskRequest request = new TaskRequest();
            request.title = parsed.title;
            request.description = parsed.description;
            request.dueDate = parsed.dueDate;
            request.priority = "MEDIUM";
            request.completed = "false";
            service.validate(request);
            Task task = service.createTask(request);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("task", task.toMap());
            ApiResponse response = new ApiResponse(201, body);
            if (idempotencyKey != null) {
                IdempotencyStore.getInstance().save(idempotencyKey, fingerprint, response);
            }
            return response;
        } catch (ServiceUnavailableException e) {
            return ErrorResponseFactory.from(e);
        } catch (BadGatewayException e) {
            return ErrorResponseFactory.from(e);
        } catch (ValidationException e) {
            return ErrorResponseFactory.from(new BadGatewayException("Model output failed validation", e.getIssues()));
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public ApiResponse createSubtask(int parentId, TaskRequest request) {
        try {
            Task task = service.createSubtask(parentId, request);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("task", task.toMap());
            return new ApiResponse(201, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public ApiResponse listSubtasks(int parentId) {
        try {
            List<Map<String, Object>> taskMaps = new ArrayList<>();
            for (Task t : service.listSubtasks(parentId)) {
                taskMaps.add(t.toMap());
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("subtasks", taskMaps);
            return new ApiResponse(200, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public ApiResponse breakDownTask(int id, String idempotencyKey) {
        try {
            String fingerprint = IdempotencyStore.fingerprintOfBreakDownTask(id);
            if (idempotencyKey != null) {
                IdempotencyStore.Record seen = IdempotencyStore.getInstance().find(idempotencyKey);
                if (seen != null) {
                    if (seen.fingerprint.equals(fingerprint)) {
                        return seen.response;
                    }
                    throw new ConflictException("Idempotency key reused with a different request");
                }
            }
            List<Task> subtasks = service.breakDownTask(id, idempotencyKey);
            List<Map<String, Object>> taskMaps = new ArrayList<>();
            for (Task t : subtasks) {
                taskMaps.add(t.toMap());
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("subtasks", taskMaps);
            ApiResponse response = new ApiResponse(201, body);
            if (idempotencyKey != null) {
                IdempotencyStore.getInstance().save(idempotencyKey, fingerprint, response);
            }
            return response;
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }

    public TaskService getService() {
        return service;
    }
}