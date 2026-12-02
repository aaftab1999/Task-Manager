package api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import exception.ApiException;
import model.Task;
import model.TaskRequest;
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
}