package app;

import api.TaskApi;
import model.TaskRequest;
import repository.InMemoryTaskRepository;
import service.TaskService;

public class Main {
      public static void main(String[] args) {
        TaskApi api = new TaskApi(new TaskService(InMemoryTaskRepository.getInstance()));

        TaskRequest r1 = new TaskRequest();
        r1.title = "Pay rent";
        r1.description = "Monthly rent";
        r1.completed = "false";
        r1.dueDate = "2026-12-01";
        r1.priority = "HIGH";
        System.out.println(api.createTask(r1));

        TaskRequest r2 = new TaskRequest();
        r2.title = "Buy milk";
        r2.description = "Grocery";
        r2.completed = "true";
        System.out.println(api.createTask(r2));

        System.out.println(api.getTask(1));
        System.out.println(api.getTask(999));
        System.out.println(api.listTasks());

        TaskRequest r3 = new TaskRequest();
        r3.title = "Pay rent updated";
        r3.description = "Monthly rent updated";
        r3.completed = "true";
        System.out.println(api.updateTask(1, r3));

        System.out.println(api.deleteTask(2));
        System.out.println(api.getTask(2));
        System.out.println(api.listTasks());

        System.out.println(api.createTaskFromText("Remind me to pay rent on the 1st of every month", null));
    }
}
