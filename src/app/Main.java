package app;

import api.TaskApi;
import model.TaskRequest;
import repository.InMemoryTaskRepository;
import service.TaskService;

public class Main {

    public static void main(String[] args) {
        TaskApi api = new TaskApi(new TaskService(InMemoryTaskRepository.getInstance()));

        System.out.println("=== Step 2 & 3: CRUD + Validation ===");

        // Create valid task
        TaskRequest r1 = new TaskRequest();
        r1.title = "Pay rent";
        r1.description = "Monthly rent";
        r1.completed = "false";
        r1.dueDate = "2026-12-01";
        r1.priority = "HIGH";
        System.out.println(api.createTask(r1));

        // Create another valid task
        TaskRequest r2 = new TaskRequest();
        r2.title = "Buy milk";
        r2.description = "Grocery";
        r2.completed = "true";
        System.out.println(api.createTask(r2));

        // Invalid: blank title -> 400
        TaskRequest bad1 = new TaskRequest();
        bad1.title = "   ";
        bad1.description = "desc";
        bad1.completed = "false";
        System.out.println(api.createTask(bad1));

        // Invalid: completed not true/false -> 400
        TaskRequest bad2 = new TaskRequest();
        bad2.title = "Task";
        bad2.description = "desc";
        bad2.completed = "yes";
        System.out.println(api.createTask(bad2));

        // Invalid: impossible date 2026-02-30 -> 400
        TaskRequest bad3 = new TaskRequest();
        bad3.title = "Task";
        bad3.description = "desc";
        bad3.completed = "false";
        bad3.dueDate = "2026-02-30";
        System.out.println(api.createTask(bad3));

        // Get existing task
        System.out.println(api.getTask(1));

        // Get unknown task -> 404
        System.out.println(api.getTask(999));

        // List all
        System.out.println(api.listTasks());

        // Update task
        TaskRequest upd = new TaskRequest();
        upd.title = "Pay rent updated";
        upd.description = "Monthly rent updated";
        upd.completed = "true";
        upd.dueDate = "2026-12-01";
        upd.priority = "MEDIUM";
        System.out.println(api.updateTask(1, upd));

        // Update unknown -> 404
        System.out.println(api.updateTask(999, upd));

        System.out.println("\n=== Step 4: AI task creation ===");
        System.out.println(api.createTaskFromText("Remind me to pay rent on the 1st of every month", null));

        System.out.println("\n=== Step 5: Subtasks and breakdown ===");
        // Create parent task
        TaskRequest parentReq = new TaskRequest();
        parentReq.title = "Plan vacation";
        parentReq.description = "Plan the summer vacation";
        parentReq.completed = "false";
        System.out.println(api.createTask(parentReq));

        // Break down parent task
        System.out.println(api.breakDownTask(2, null));

        // List subtasks of parent (id 2)
        System.out.println(api.listSubtasks(2));

        // Try breaking down a subtask -> 400
        System.out.println(api.breakDownTask(3, null));

        // Delete parent -> cascades subtasks
        System.out.println(api.deleteTask(2));
        System.out.println(api.listSubtasks(2));
        System.out.println(api.listTasks());
    }
}