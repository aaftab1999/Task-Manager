package parser;

import model.ParsedTask;

public class RuleBasedTaskParser implements TaskParser {
    @Override
    public ParsedTask parse(String text, String today) {
        ParsedTask parsed = new ParsedTask();
        parsed.title = text;
        parsed.description = "Task created from: " + text;
        String lower = text.toLowerCase();
        if (lower.contains("every month") || lower.contains("monthly")) {
            parsed.recurrence = "monthly";
        }
        return parsed;
    }
}