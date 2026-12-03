package app;

import api.ApiResponse;
import api.TaskApi;
import model.TaskQuery;
import model.TaskRequest;
import parser.FakeLlmClient;
import parser.FaultyLlmClient;
import parser.LlmTaskParser;
import parser.ParserFactory;
import repository.InMemoryTaskRepository;
import service.TaskService;

public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== TestRunner (offline, no API key) ===\n");

        testCreateTaskValid();
        testCreateTaskBlankTitle();
        testCreateTaskInvalidCompleted();
        testCreateTaskImpossibleDate();
        testCreateTaskInvalidPriority();
        testGetTaskNotFound();
        testUpdateTaskNotFound();
        testDeleteTaskNotFound();
        testListTasks();
        testCreateTaskFromTextFakeGood();
        testCreateTaskFromTextFakeBadTitle();
        testCreateTaskFromTextFakeMalformedJson();
        testCreateTaskFromTextFaultyNetwork();
        testCreateTaskFromTextMissingKey503();
        testIdempotencySameKeySameRequest();
        testIdempotencySameKeyDifferentRequest();
        testSubtaskOfSubtask();
        testBreakDownTask();
        testListSubtasks();
        testFilterAndSort();
        testPaginationBeyondLastPage();
        testListByPriorityInvalid();

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    static void check(String name, Object expected, Object actual) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + "  (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    // ---- helpers ----

    static TaskApi freshApi() {
        return new TaskApi(new TaskService(InMemoryTaskRepository.getInstance()));
    }

    static void resetSingletons() {
        try {
            java.lang.reflect.Field instField = InMemoryTaskRepository.class.getDeclaredField("instance");
            instField.setAccessible(true);
            instField.set(null, null);
            java.lang.reflect.Field idemField = repository.IdempotencyStore.class.getDeclaredField("instance");
            idemField.setAccessible(true);
            idemField.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ---- tests ----

    static void testCreateTaskValid() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "Pay rent";
        r.description = "Monthly rent";
        r.completed = "false";
        r.dueDate = "2026-12-01";
        r.priority = "HIGH";
        ApiResponse resp = api.createTask(r, null);
        check("createTask valid -> 201", 201, resp.getStatus());
    }

    static void testCreateTaskBlankTitle() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "   ";
        r.description = "desc";
        r.completed = "false";
        ApiResponse resp = api.createTask(r, null);
        check("createTask blank title -> 400", 400, resp.getStatus());
    }

    static void testCreateTaskInvalidCompleted() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "Task";
        r.description = "desc";
        r.completed = "yes";
        ApiResponse resp = api.createTask(r, null);
        check("createTask invalid completed -> 400", 400, resp.getStatus());
    }

    static void testCreateTaskImpossibleDate() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "Task";
        r.description = "desc";
        r.completed = "false";
        r.dueDate = "2026-02-30";
        ApiResponse resp = api.createTask(r, null);
        check("createTask impossible date -> 400", 400, resp.getStatus());
    }

    static void testCreateTaskInvalidPriority() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "Task";
        r.description = "desc";
        r.completed = "false";
        r.priority = "URGENT";
        ApiResponse resp = api.createTask(r, null);
        check("createTask invalid priority -> 400", 400, resp.getStatus());
    }

    static void testGetTaskNotFound() {
        resetSingletons();
        TaskApi api = freshApi();
        ApiResponse resp = api.getTask(999);
        check("getTask unknown id -> 404", 404, resp.getStatus());
    }

    static void testUpdateTaskNotFound() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "T";
        r.description = "D";
        r.completed = "false";
        ApiResponse resp = api.updateTask(999, r);
        check("updateTask unknown id -> 404", 404, resp.getStatus());
    }

    static void testDeleteTaskNotFound() {
        resetSingletons();
        TaskApi api = freshApi();
        ApiResponse resp = api.deleteTask(999);
        check("deleteTask unknown id -> 404", 404, resp.getStatus());
    }

    static void testListTasks() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "T";
        r.description = "D";
        r.completed = "false";
        api.createTask(r, null);
        ApiResponse resp = api.listTasks(new TaskQuery.Builder().build());
        check("listTasks -> 200", 200, resp.getStatus());
    }

    static void testCreateTaskFromTextFakeGood() {
        resetSingletons();
        TaskService svc = new TaskService(InMemoryTaskRepository.getInstance());
        TaskApi api = new TaskApi(svc, new LlmTaskParser(new FakeLlmClient(
                "{\"title\":\"Pay rent\",\"description\":\"Monthly rent\",\"dueDate\":\"2026-12-01\",\"recurrence\":\"monthly\"}")));
        ApiResponse resp = api.createTaskFromText("pay rent monthly", null);
        check("createTaskFromText fake good -> 201", 201, resp.getStatus());
    }

    static void testCreateTaskFromTextFakeBadTitle() {
        resetSingletons();
        TaskService svc = new TaskService(InMemoryTaskRepository.getInstance());
        TaskApi api = new TaskApi(svc, new LlmTaskParser(new FakeLlmClient(
                "{\"title\":\"  \",\"description\":\"x\",\"dueDate\":null,\"recurrence\":null}")));
        ApiResponse resp = api.createTaskFromText("bad title", null);
        check("createTaskFromText empty title -> 502", 502, resp.getStatus());
    }

    static void testCreateTaskFromTextFakeMalformedJson() {
        resetSingletons();
        TaskService svc = new TaskService(InMemoryTaskRepository.getInstance());
        TaskApi api = new TaskApi(svc, new LlmTaskParser(new FakeLlmClient("not json at all")));
        ApiResponse resp = api.createTaskFromText("bad", null);
        check("createTaskFromText malformed JSON -> 502", 502, resp.getStatus());
    }

    static void testCreateTaskFromTextFaultyNetwork() {
        resetSingletons();
        TaskService svc = new TaskService(InMemoryTaskRepository.getInstance());
        TaskApi api = new TaskApi(svc, new LlmTaskParser(new FaultyLlmClient(true, null)));
        ApiResponse resp = api.createTaskFromText("bad", null);
        check("createTaskFromText network fail -> 502", 502, resp.getStatus());
    }

    static void testCreateTaskFromTextMissingKey503() {
        resetSingletons();
        TaskService svc = new TaskService(InMemoryTaskRepository.getInstance());
        TaskApi api = new TaskApi(svc); // no parser injected -> uses ParserFactory
        ApiResponse resp = api.createTaskFromText("test", null);
        check("createTaskFromText missing key -> 503", 503, resp.getStatus());
    }

    static void testIdempotencySameKeySameRequest() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "Idem";
        r.description = "D";
        r.completed = "false";
        ApiResponse r1 = api.createTask(r, "key-1");
        ApiResponse r2 = api.createTask(r, "key-1");
        check("idempotency same key same request -> same response", r1.toJson(), r2.toJson());
        ApiResponse list = api.listTasks(new TaskQuery.Builder().build());
        check("idempotency only one task created", 1,
                ((java.util.List<?>) ((java.util.Map<?, ?>) list.getBody()).get("tasks")).size());
    }

    static void testIdempotencySameKeyDifferentRequest() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r1 = new TaskRequest();
        r1.title = "A";
        r1.description = "D";
        r1.completed = "false";
        api.createTask(r1, "key-1");
        TaskRequest r2 = new TaskRequest();
        r2.title = "B";
        r2.description = "D";
        r2.completed = "false";
        ApiResponse resp = api.createTask(r2, "key-1");
        check("idempotency same key different request -> 422", 422, resp.getStatus());
    }

    static void testSubtaskOfSubtask() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest p = new TaskRequest();
        p.title = "Parent";
        p.description = "D";
        p.completed = "false";
        api.createTask(p, null);
        TaskRequest s1 = new TaskRequest();
        s1.title = "Subtask";
        s1.description = "D";
        s1.completed = "false";
        api.createSubtask(1, s1);
        TaskRequest s2 = new TaskRequest();
        s2.title = "Sub-subtask";
        s2.description = "D";
        s2.completed = "false";
        ApiResponse resp = api.createSubtask(2, s2);
        check("subtask of subtask -> 400", 400, resp.getStatus());
    }

    static void testBreakDownTask() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest p = new TaskRequest();
        p.title = "Buy milk and eggs";
        p.description = "D";
        p.completed = "false";
        api.createTask(p, null);
        ApiResponse resp = api.breakDownTask(1, null);
        check("breakDownTask -> 201", 201, resp.getStatus());
    }

    static void testListSubtasks() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest p = new TaskRequest();
        p.title = "Parent";
        p.description = "D";
        p.completed = "false";
        api.createTask(p, null);
        TaskRequest s = new TaskRequest();
        s.title = "Sub";
        s.description = "D";
        s.completed = "false";
        api.createSubtask(1, s);
        ApiResponse resp = api.listSubtasks(1);
        check("listSubtasks -> 200", 200, resp.getStatus());
    }

    static void testFilterAndSort() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest t1 = new TaskRequest();
        t1.title = "Pay rent";
        t1.description = "Rent";
        t1.completed = "true";
        t1.priority = "HIGH";
        TaskRequest t2 = new TaskRequest();
        t2.title = "Buy milk";
        t2.description = "Milk";
        t2.completed = "false";
        t2.priority = "LOW";
        api.createTask(t1, null);
        api.createTask(t2, null);
        TaskQuery q = new TaskQuery.Builder().priority(model.Priority.HIGH).build();
        ApiResponse resp = api.listTasks(q);
        check("filter by priority HIGH -> 200", 200, resp.getStatus());
    }

    static void testPaginationBeyondLastPage() {
        resetSingletons();
        TaskApi api = freshApi();
        TaskRequest r = new TaskRequest();
        r.title = "T";
        r.description = "D";
        r.completed = "false";
        api.createTask(r, null);
        TaskQuery q = new TaskQuery.Builder().page(5).pageSize(10).build();
        ApiResponse resp = api.listTasks(q);
        check("page beyond last -> empty list", 200, resp.getStatus());
    }

    static void testListByPriorityInvalid() {
        resetSingletons();
        TaskApi api = freshApi();
        ApiResponse resp = api.listByPriority("URGENT");
        check("listByPriority invalid -> 400", 400, resp.getStatus());
    }
}