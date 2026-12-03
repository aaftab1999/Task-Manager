package service;

import model.Task;
import java.util.Comparator;

public class CreatedAtSort implements SortStrategy {
    private final boolean ascending;

    public CreatedAtSort(boolean ascending) {
        this.ascending = ascending;
    }

    @Override
    public Comparator<Task> comparator() {
        Comparator<Task> c = Comparator.comparingLong(Task::getCreatedAt);
        return ascending ? c : c.reversed();
    }
}