package repository;

import api.ApiResponse;
import model.TaskRequest;

import java.util.HashMap;
import java.util.Map;

public class IdempotencyStore {
    private static IdempotencyStore instance;
    private final Map<String, Record> records = new HashMap<>();

    private IdempotencyStore() {
    }

    public static synchronized IdempotencyStore getInstance() {
        if (instance == null) {
            instance = new IdempotencyStore();
        }
        return instance;
    }

    public synchronized Record find(String key) {
        return records.get(key);
    }

    public synchronized void save(String key, String fingerprint, ApiResponse response) {
        records.put(key, new Record(fingerprint, response));
    }

    public static String fingerprintOfCreateTask(TaskRequest request) {
        StringBuilder sb = new StringBuilder("createTask|");
        sb.append(lengthValue(request.title));
        sb.append(lengthValue(request.description));
        sb.append(lengthValue(request.completed));
        sb.append(lengthValue(request.dueDate));
        sb.append(lengthValue(request.priority));
        return sb.toString();
    }

    public static String fingerprintOfCreateTaskFromText(String text) {
        StringBuilder sb = new StringBuilder("createTaskFromText|");
        sb.append(lengthValue(text));
        return sb.toString();
    }

    public static String fingerprintOfBreakDownTask(int id) {
        return "breakDownTask|" + id;
    }

    private static String lengthValue(String v) {
        if (v == null)
            return "0:";
        return v.length() + ":" + v;
    }

    public static class Record {
        public final String fingerprint;
        public final ApiResponse response;

        Record(String fingerprint, ApiResponse response) {
            this.fingerprint = fingerprint;
            this.response = response;
        }
    }
}