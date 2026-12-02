package service;

import java.util.List;

import model.Task;
import model.TaskRequest;

public interface BreakdownStrategy {
    List<TaskRequest> breakdown(Task parent, String today);
}
