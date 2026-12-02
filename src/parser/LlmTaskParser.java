package parser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import exception.BadGatewayException;
import exception.FieldIssue;
import model.ParsedTask;

public class LlmTaskParser implements TaskParser {
    private final LlmClient client;

    public LlmTaskParser(LlmClient client) {
        this.client = client;
    }

    @Override
    public ParsedTask parse(String text, String today) {
        String prompt = buildPrompt(text, today);
        String reply;
        try {
            reply = client.send(prompt);
        } catch (IOException e) {
            throw new BadGatewayException("LLM call failed: " + e.getMessage());
        }
        Map<String, String> fields;
        try {
            fields = SimpleJson.parseFlat(reply);
        } catch (IllegalArgumentException e) {
            List<FieldIssue> issues = new ArrayList<>();
            issues.add(new FieldIssue("title", "model did not return valid JSON"));
            throw new BadGatewayException("Model reply is not valid JSON", issues);
        }
        ParsedTask parsed = new ParsedTask();
        parsed.title = fields.get("title");
        parsed.description = fields.get("description");
        parsed.dueDate = fields.get("dueDate");
        parsed.recurrence = fields.get("recurrence");
        return parsed;
    }

    private String buildPrompt(String text, String today) {
        return "Today's date is " + today + " (format YYYY-MM-DD).\n"
                + "Turn the user's text into ONE task.\n"
                + "Reply with ONLY a JSON object, no explanation, no code fences, with exactly these fields:\n"
                + "  \"title\": short string, required\n"
                + "  \"description\": string, required\n"
                + "  \"dueDate\": YYYY-MM-DD or null\n"
                + "  \"recurrence\": string such as \"monthly\", or null\n"
                + "User text: " + text;
    }

}
