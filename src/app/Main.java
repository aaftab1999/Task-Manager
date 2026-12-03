package app;

import api.TaskApi;
import event.AuditTrailListener;
import event.ConsoleLogListener;
import model.Priority;
import model.TaskQuery;
import model.TaskRequest;
import repository.InMemoryTaskRepository;
import service.TaskService;

public class Main {

    public static void main(String[] args) {
        TaskApi api = new TaskApi(new TaskService(InMemoryTaskRepository.getInstance()));

        System.out.println("=== Step 2 & 3: CRUD + Validation ===");

        TaskRequest r1 = new TaskRequest();
        r1.title = "Pay rent";
        r1.description = "Monthly rent";
        r1.completed = "false";
        r1.dueDate = "2026-12-01";
        r1.priority = "HIGH";
        System.out.println(api.createTask(r1, null));

        TaskRequest r2 = new TaskRequest();
        r2.title = "Buy milk";
        r2.description = "Grocery";
        r2.completed = "true";
        System.out.println(api.createTask(r2, null));

        TaskRequest bad1 = new TaskRequest();
        bad1.title = "   ";
        bad1.description = "desc";
        bad1.completed = "false";
        System.out.println(api.createTask(bad1, null));

        TaskRequest bad2 = new TaskRequest();
        bad2.title = "Task";
        bad2.description = "desc";
        bad2.completed = "yes";
        System.out.println(api.createTask(bad2, null));

        TaskRequest bad3 = new TaskRequest();
        bad3.title = "Task";
        bad3.description = "desc";
        bad3.completed = "false";
        bad3.dueDate = "2026-02-30";
        System.out.println(api.createTask(bad3, null));

        System.out.println(api.getTask(1));
        System.out.println(api.getTask(999));
        System.out.println(api.listTasks(new TaskQuery.Builder().build()));

        TaskRequest upd = new TaskRequest();
        upd.title = "Pay rent updated";
        upd.description = "Monthly rent updated";
        upd.completed = "true";
        upd.dueDate = "2026-12-01";
        upd.priority = "MEDIUM";
        System.out.println(api.updateTask(1, upd));
        System.out.println(api.updateTask(999, upd));

        System.out.println("\n=== Step 4: AI task creation ===");
        System.out.println(api.createTaskFromText("Remind me to pay rent on the 1st of every month", null));

        System.out.println("\n=== Step 5: Subtasks and breakdown ===");
        TaskRequest parentReq = new TaskRequest();
        parentReq.title = "Plan vacation";
        parentReq.description = "Plan the summer vacation";
        parentReq.completed = "false";
        System.out.println(api.createTask(parentReq, null));

        System.out.println(api.breakDownTask(2, null));
        System.out.println(api.listSubtasks(2));
        System.out.println(api.breakDownTask(3, null));
        System.out.println(api.deleteTask(2));
        System.out.println(api.listSubtasks(2));
        System.out.println(api.listTasks(new TaskQuery.Builder().build()));

        System.out.println("\n=== Step 6: Idempotency ===");
        TaskRequest idemReq = new TaskRequest();
        idemReq.title = "Idempotent task";
        idemReq.description = "Should appear once";
        idemReq.completed = "false";
        System.out.println(api.createTask(idemReq, "key-1"));
        System.out.println(api.createTask(idemReq, "key-1"));

        TaskRequest idemReq2 = new TaskRequest();
        idemReq2.title = "Different task";
        idemReq2.description = "Different request";
        idemReq2.completed = "false";
        System.out.println(api.createTask(idemReq2, "key-1"));

        System.out.println(api.listTasks(new TaskQuery.Builder().build()));
        System.out.println("\n=== Step 7: Filtering, search, sort, pagination ===");

        TaskRequest t1 = new TaskRequest();
        t1.title = "Pay rent";
        t1.description = "Monthly rent";
        t1.completed = "true";
        t1.priority = "HIGH";
        t1.dueDate = "2026-12-01";
        TaskRequest t2 = new TaskRequest();
        t2.title = "Buy milk";
        t2.description = "Grocery shopping";
        t2.completed = "false";
        t2.priority = "LOW";
        TaskRequest t3 = new TaskRequest();
        t3.title = "Call mom";
        t3.description = "Family call";
        t3.completed = "false";
        t3.priority = "MEDIUM";
        t3.dueDate = "2026-11-15";
        api.createTask(t1, null);
        api.createTask(t2, null);
        api.createTask(t3, null);

        TaskQuery q1 = new TaskQuery.Builder().completed(true).build();
        System.out.println("completed=true: " + api.listTasks(q1).toJson());

        TaskQuery q2 = new TaskQuery.Builder().priority(Priority.LOW).build();
        System.out.println("priority=LOW: " + api.listTasks(q2).toJson());

        TaskQuery q3 = new TaskQuery.Builder().search("rent").build();
        System.out.println("search=rent: " + api.listTasks(q3).toJson());

        TaskQuery q4 = new TaskQuery.Builder().sortBy("dueDate").order("asc").build();
        System.out.println("sort by dueDate asc: " + api.listTasks(q4).toJson());

        TaskQuery q5 = new TaskQuery.Builder().page(1).pageSize(2).build();
        System.out.println("page 1 size 2: " + api.listTasks(q5).toJson());

        TaskQuery q6 = new TaskQuery.Builder().page(2).pageSize(2).build();
        System.out.println("page 2 size 2: " + api.listTasks(q6).toJson());

        TaskQuery q7 = new TaskQuery.Builder().search("").sortBy("createdAt").order("desc").page(1).pageSize(5).build();
        System.out.println("combined: " + api.listTasks(q7).toJson());

        System.out.println("listByPriority HIGH: " + api.listByPriority("HIGH").toJson());
        System.out.println("listByPriority INVALID: " + api.listByPriority("URGENT").toJson());

        System.out.println("\n=== Step 8: Observer pattern ===");

        TaskService obsService = new TaskService(InMemoryTaskRepository.getInstance());
        TaskApi obsApi = new TaskApi(obsService);

        ConsoleLogListener consoleListener = new ConsoleLogListener();
        AuditTrailListener auditListener = new AuditTrailListener();
        obsService.addListener(consoleListener);
        obsService.addListener(auditListener);

        TaskRequest obsReq = new TaskRequest();
        obsReq.title = "Observer test";
        obsReq.description = "Testing observer";
        obsReq.completed = "false";
        obsApi.createTask(obsReq, null);

        obsService.removeListener(consoleListener);

        TaskRequest obsReq2 = new TaskRequest();
        obsReq2.title = "Second observer test";
        obsReq2.description = "After removing console listener";
        obsReq2.completed = "false";
        obsApi.createTask(obsReq2, null);

        auditListener.printCounts();
    }
}