package service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import exception.BadGatewayException;
import model.Task;
import model.TaskRequest;
import parser.LlmClient;

public class LlmBreakdownStrategy implements BreakdownStrategy {
    private final LlmClient client;

    public LlmBreakdownStrategy(LlmClient client) {
        this.client = client;
    }

    @Override
    public List<TaskRequest> breakdown(Task parent, String today) {
        String prompt = buildPrompt(parent, today);
        String reply;
        try {
            reply = client.send(prompt);
        } catch (IOException e) {
            throw new BadGatewayException("LLM breakdown call failed: " + e.getMessage());
        }
        List<TaskRequest> result = new ArrayList<>();
        String[] lines = reply.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isBlank())
                continue;
            String[] parts = line.split("\\|", 2);
            String title = parts[0].trim();
            String description = parts.length > 1 ? parts[1].trim() : "";
            TaskRequest r = new TaskRequest();
            r.title = title;
            r.description = description;
            r.completed = "false";
            r.priority = "MEDIUM";
            result.add(r);
        }
        return result;
    }

    private String buildPrompt(Task parent, String today) {
        return "Today's date is " + today + " (format YYYY-MM-DD).\n"
                + "Break the following task into subtasks.\n"
                + "Parent task: " + parent.getTitle() + " - " + parent.getDescription() + "\n"
                + "Reply with ONLY subtask lines, one per line, format: title|description\n"
                + "No explanation, no code fences, no empty lines.\n"
                + "Example:\nBuy groceries|Get milk and eggs\nCook dinner|Prepare pasta";
    }
}
