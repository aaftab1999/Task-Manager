package api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import exception.ApiException;
import exception.FieldIssue;
import exception.ValidationException;

public class ErrorResponseFactory {
    private ErrorResponseFactory() {
    }

    public static ApiResponse from(ApiException e) {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("code", e.getCode());
        err.put("message", e.getMessage());
        List<Map<String, String>> details = new ArrayList<>();
        if (e instanceof ValidationException) {
            for (FieldIssue issue : ((ValidationException) e).getIssues()) {
                Map<String, String> d = new LinkedHashMap<>();
                d.put("field", issue.getField());
                d.put("issue", issue.getIssue());
                details.add(d);
            }
        }
        err.put("details", details);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", err);
        return new ApiResponse(e.getStatus(), body);
    }

    public static ApiResponse fromUnexpected(Exception e) {
        // e.printStackTrace(); // temporary debug
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("code", "INTERNAL_ERROR");
        err.put("message", "Internal server error");
        err.put("details", new ArrayList<>());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", err);
        return new ApiResponse(500, body);
    }
}