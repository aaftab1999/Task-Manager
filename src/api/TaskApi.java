package api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import exception.ApiException;
import exception.BadGatewayException;
import exception.FieldIssue;
import exception.ServiceUnavailableException;
import exception.ValidationException;
import model.ParsedTask;
import model.Task;
import model.TaskRequest;
import parser.ParserFactory;
import parser.TaskParser;
import service.DateHelper;
import service.TaskService;

public class TaskApi {
    private final TaskService service;

    public TaskApi(TaskService service) {
        this.service = service;
    }

    public ApiResponse createTask(TaskRequest request) {
        try {
            Task task = service.createTask(request);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("task", task.toMap());
            return new ApiResponse(201, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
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

    public ApiResponse listTasks() {
        try {
            List<Map<String, Object>> taskMaps = new ArrayList<>();
            for (Task t : service.listTasks()) {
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
            TaskParser parser = ParserFactory.getParser();
            String today = DateHelper.today();
            ParsedTask parsed = parser.parse(text, today);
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
            return new ApiResponse(201, body);
        } catch (ServiceUnavailableException e) {
            return ErrorResponseFactory.from(e);
        } catch (BadGatewayException e) {
            return ErrorResponseFactory.from(e);
        } catch (ValidationException e) {
            List<FieldIssue> issues = e.getIssues();
            throw new BadGatewayException("Model output failed validation", issues);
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
            List<Task> subtasks = service.breakDownTask(id, idempotencyKey);
            List<Map<String, Object>> taskMaps = new ArrayList<>();
            for (Task t : subtasks) {
                taskMaps.add(t.toMap());
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("subtasks", taskMaps);
            return new ApiResponse(201, body);
        } catch (ApiException e) {
            return ErrorResponseFactory.from(e);
        } catch (Exception e) {
            return ErrorResponseFactory.fromUnexpected(e);
        }
    }
}