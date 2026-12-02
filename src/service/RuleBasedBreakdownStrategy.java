package service;

import java.util.ArrayList;
import java.util.List;

import model.Task;
import model.TaskRequest;

public class RuleBasedBreakdownStrategy implements BreakdownStrategy {
    @Override
    public List<TaskRequest> breakdown(Task parent, String today) {
        List<TaskRequest> result = new ArrayList<>();
        String[] parts = parent.getTitle().split("\\s*(?:and|,)\\s*");
        for (String part : parts) {
            if (!part.isBlank()) {
                TaskRequest r = new TaskRequest();
                r.title = part.trim();
                r.description = "Subtask of: " + parent.getTitle();
                r.completed = "false";
                r.priority = "MEDIUM";
                result.add(r);
            }
        }
        return result;
    }
}
