package model;

public class TaskQuery {
    public Boolean completed;
    public Priority priority;
    public String search;
    public String sortBy;
    public String order;
    public int page;
    public int pageSize;

    private TaskQuery(Builder b) {
        this.completed = b.completed;
        this.priority = b.priority;
        this.search = b.search;
        this.sortBy = b.sortBy;
        this.order = b.order;
        this.page = b.page;
        this.pageSize = b.pageSize;
    }

    public static class Builder {
        private Boolean completed;
        private Priority priority;
        private String search;
        private String sortBy;
        private String order;
        private int page = 1;
        private int pageSize = 10;

        public Builder completed(Boolean completed) {
            this.completed = completed;
            return this;
        }

        public Builder priority(Priority priority) {
            this.priority = priority;
            return this;
        }

        public Builder search(String search) {
            this.search = search;
            return this;
        }

        public Builder sortBy(String sortBy) {
            this.sortBy = sortBy;
            return this;
        }

        public Builder order(String order) {
            this.order = order;
            return this;
        }

        public Builder page(int page) {
            this.page = page;
            return this;
        }

        public Builder pageSize(int pageSize) {
            this.pageSize = pageSize;
            return this;
        }

        public TaskQuery build() {
            return new TaskQuery(this);
        }
    }
}