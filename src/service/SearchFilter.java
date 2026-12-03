package service;

import model.Task;

public class SearchFilter implements TaskFilter {
    private final String term;

    public SearchFilter(String term) {
        this.term = term.toLowerCase();
    }

    @Override
    public boolean matches(Task task) {
        return (task.getTitle() != null && task.getTitle().toLowerCase().contains(term))
                || (task.getDescription() != null && task.getDescription().toLowerCase().contains(term));
    }
}