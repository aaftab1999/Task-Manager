package event;

import model.Task;

import java.util.LinkedHashMap;
import java.util.Map;

public class AuditTrailListener implements TaskEventListener {
    private final Map<String, Integer> counts = new LinkedHashMap<>();

    @Override
    public void onEvent(String eventType, Task task) {
        counts.merge(eventType, 1, Integer::sum);
    }

    public Map<String, Integer> getCounts() {
        return new LinkedHashMap<>(counts);
    }

    public void printCounts() {
        System.out.println("[AUDIT] " + counts);
    }
}