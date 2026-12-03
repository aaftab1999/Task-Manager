package service;

import model.Task;
import java.util.Comparator;

public class DueDateSort implements SortStrategy {
    private final boolean ascending;

    public DueDateSort(boolean ascending) {
        this.ascending = ascending;
    }

    @Override
    public Comparator<Task> comparator() {
        Comparator<Task> c = Comparator.comparing(
                Task::getDueDate,
                Comparator.nullsFirst(Comparator.naturalOrder()));
        return ascending ? c : c.reversed();
    }
}