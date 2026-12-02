package app;

import api.TaskApi;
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
        System.out.println(api.listTasks());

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
        System.out.println(api.listTasks());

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

        System.out.println(api.listTasks());
    }
}