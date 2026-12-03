package app;

import api.TaskApi;
import event.AuditTrailListener;
import event.ConsoleLogListener;
import model.Priority;
import model.TaskQuery;
import model.TaskRequest;
import repository.InMemoryTaskRepository;
import service.TaskService;

import java.util.Scanner;

public class Main {

    private static TaskApi api;
    private static TaskService obsService;
    private static TaskApi obsApi;
    private static ConsoleLogListener consoleListener;
    private static AuditTrailListener auditListener;
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        api = new TaskApi(new TaskService(InMemoryTaskRepository.getInstance()));

        obsService = new TaskService(InMemoryTaskRepository.getInstance());
        obsApi = new TaskApi(obsService);
        consoleListener = new ConsoleLogListener();
        auditListener = new AuditTrailListener();
        obsService.addListener(consoleListener);
        obsService.addListener(auditListener);

        System.out.println("Task Manager started");
        printMenu();

        while (true) {
            System.out.print("\n> ");
            String line = sc.nextLine();
            if (line == null || line.isBlank())
                continue;

            String[] parts = line.trim().split("\\s+", 2);
            String cmd = parts[0].toLowerCase();
            String rest = parts.length > 1 ? parts[1] : "";

            switch (cmd) {
                case "help":
                    printMenu();
                    break;
                case "exit":
                case "quit":
                    System.out.println("Goodbye!");
                    return;
                case "create":
                    handleCreate(rest);
                    break;
                case "get":
                    handleGet(rest);
                    break;
                case "list":
                    handleList(rest);
                    break;
                case "update":
                    handleUpdate(rest);
                    break;
                case "delete":
                    handleDelete(rest);
                    break;
                case "fromtext":
                    handleFromText(rest);
                    break;
                case "subtask":
                    handleSubtask(rest);
                    break;
                case "subtasks":
                    handleListSubtasks(rest);
                    break;
                case "breakdown":
                    handleBreakdown(rest);
                    break;
                case "priority":
                    handlePriority(rest);
                    break;
                case "observer":
                    handleObserver(rest);
                    break;
                case "reset":
                    resetSingletons();
                    System.out.println("Singletons reset.");
                    break;
                default:
                    System.out.println("Unknown command. Type 'help' for available commands.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("=== Commands ===");
        System.out.println("  create <title>|<description>|<completed>|<dueDate>|<priority> [idempotencyKey]");
        System.out.println("  get <id>");
        System.out.println(
                "  list [completed:true|false] [priority:LOW|MEDIUM|HIGH] [search:<text>] [sortBy:createdAt|dueDate] [order:asc|desc] [page:<n>] [pageSize:<n>]");
        System.out.println("  update <id> <title>|<description>|<completed>|<dueDate>|<priority>");
        System.out.println("  delete <id>");
        System.out.println("  fromtext <text> [idempotencyKey]");
        System.out.println("  subtask <parentId> <title>|<description>|<completed>|<dueDate>|<priority>");
        System.out.println("  subtasks <parentId>");
        System.out.println("  breakdown <id> [idempotencyKey]");
        System.out.println("  priority <LOW|MEDIUM|HIGH|INVALID>");
        System.out.println("  observer <add|remove|print|test>");
        System.out.println("  reset");
        System.out.println("  help");
        System.out.println("  exit");
    }

    private static TaskRequest parseRequest(String fields) {
        TaskRequest req = new TaskRequest();
        String[] f = fields.split("\\|", -1);
        if (f.length >= 1)
            req.title = f[0];
        if (f.length >= 2)
            req.description = f[1];
        if (f.length >= 3)
            req.completed = f[2];
        if (f.length >= 4)
            req.dueDate = f[3].isBlank() ? null : f[3];
        if (f.length >= 5)
            req.priority = f[4].isBlank() ? null : f[4];
        return req;
    }

    private static void handleCreate(String rest) {
        String[] f = rest.split("\\|", -1);
        String key = null;
        StringBuilder fields = new StringBuilder();
        if (f.length >= 6) {
            key = f[5].isBlank() ? null : f[5];
            for (int i = 0; i < 5; i++) {
                if (i > 0)
                    fields.append("|");
                fields.append(f[i]);
            }
        } else {
            fields.append(rest);
        }
        TaskRequest req = parseRequest(fields.toString());
        System.out.println(api.createTask(req, key));
    }

    private static void handleGet(String rest) {
        try {
            int id = Integer.parseInt(rest.trim());
            System.out.println(api.getTask(id));
        } catch (NumberFormatException e) {
            System.out.println("Usage: get <id>");
        }
    }

    private static void handleList(String rest) {
        TaskQuery.Builder b = new TaskQuery.Builder();
        if (rest != null) {
            String[] tokens = rest.split("\\s+");
            for (String token : tokens) {
                if (token.startsWith("completed:")) {
                    b.completed(Boolean.parseBoolean(token.substring("completed:".length())));
                } else if (token.startsWith("priority:")) {
                    String val = token.substring("priority:".length());
                    try {
                        b.priority(Priority.valueOf(val.toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid priority: " + val);
                        return;
                    }
                } else if (token.startsWith("search:")) {
                    b.search(token.substring("search:".length()));
                } else if (token.startsWith("sortBy:")) {
                    b.sortBy(token.substring("sortBy:".length()));
                } else if (token.startsWith("order:")) {
                    b.order(token.substring("order:".length()));
                } else if (token.startsWith("page:")) {
                    b.page(Integer.parseInt(token.substring("page:".length())));
                } else if (token.startsWith("pageSize:")) {
                    b.pageSize(Integer.parseInt(token.substring("pageSize:".length())));
                }
            }
        }
        System.out.println(api.listTasks(b.build()));
    }

    private static void handleUpdate(String rest) {
        String[] f = rest.split("\\|", -1);
        try {
            int id = Integer.parseInt(f[0].trim());
            StringBuilder fields = new StringBuilder();
            if (f.length > 1) {
                fields.append(f[1]);
                for (int i = 2; i < f.length; i++) {
                    fields.append("|").append(f[i]);
                }
            }
            TaskRequest req = parseRequest(fields.toString());
            System.out.println(api.updateTask(id, req));
        } catch (NumberFormatException e) {
            System.out.println("Usage: update <id>|<title>|<description>|<completed>|<dueDate>|<priority>");
        }
    }

    private static void handleDelete(String rest) {
        try {
            int id = Integer.parseInt(rest.trim());
            System.out.println(api.deleteTask(id));
        } catch (NumberFormatException e) {
            System.out.println("Usage: delete <id>");
        }
    }

    private static void handleFromText(String rest) {
        String[] f = rest.split("\\|", -1);
        String text = f[0];
        String key = f.length > 1 && !f[1].isBlank() ? f[1] : null;
        System.out.println(api.createTaskFromText(text, key));
    }

    private static void handleSubtask(String rest) {
        String[] f = rest.split("\\|", -1);
        try {
            int parentId = Integer.parseInt(f[0].trim());
            StringBuilder fields = new StringBuilder();
            if (f.length > 1) {
                fields.append(f[1]);
                for (int i = 2; i < f.length; i++) {
                    fields.append("|").append(f[i]);
                }
            }
            TaskRequest req = parseRequest(fields.toString());
            System.out.println(api.createSubtask(parentId, req));
        } catch (NumberFormatException e) {
            System.out.println("Usage: subtask <parentId>|<title>|<description>|<completed>|<dueDate>|<priority>");
        }
    }

    private static void handleListSubtasks(String rest) {
        try {
            int parentId = Integer.parseInt(rest.trim());
            System.out.println(api.listSubtasks(parentId));
        } catch (NumberFormatException e) {
            System.out.println("Usage: subtasks <parentId>");
        }
    }

    private static void handleBreakdown(String rest) {
        String[] f = rest.split("\\|", -1);
        try {
            int id = Integer.parseInt(f[0].trim());
            String key = f.length > 1 && !f[1].isBlank() ? f[1] : null;
            System.out.println(api.breakDownTask(id, key));
        } catch (NumberFormatException e) {
            System.out.println("Usage: breakdown <id>|[idempotencyKey]");
        }
    }

    private static void handlePriority(String rest) {
        String level = rest.trim();
        System.out.println(api.listByPriority(level));
    }

    private static void handleObserver(String rest) {
        switch (rest.trim().toLowerCase()) {
            case "add":
                obsService.addListener(consoleListener);
                obsService.addListener(auditListener);
                System.out.println("Listeners added.");
                break;
            case "remove":
                obsService.removeListener(consoleListener);
                System.out.println("ConsoleLogListener removed.");
                break;
            case "print":
                auditListener.printCounts();
                break;
            case "test":
                System.out.println("--- Observer test ---");
                TaskRequest obsReq = new TaskRequest();
                obsReq.title = "Observer test task";
                obsReq.description = "Testing observer pattern";
                obsReq.completed = "false";
                System.out.println(obsApi.createTask(obsReq, null));
                obsService.removeListener(consoleListener);
                TaskRequest obsReq2 = new TaskRequest();
                obsReq2.title = "Second observer test";
                obsReq2.description = "After removing console listener";
                obsReq2.completed = "false";
                System.out.println(obsApi.createTask(obsReq2, null));
                auditListener.printCounts();
                break;
            default:
                System.out.println("Usage: observer <add|remove|print|test>");
        }
    }

    private static void resetSingletons() {
        try {
            java.lang.reflect.Field f1 = InMemoryTaskRepository.class.getDeclaredField("instance");
            f1.setAccessible(true);
            f1.set(null, null);
            java.lang.reflect.Field f2 = repository.IdempotencyStore.class.getDeclaredField("instance");
            f2.setAccessible(true);
            f2.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
