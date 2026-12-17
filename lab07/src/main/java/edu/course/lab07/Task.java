package edu.course.lab07;

import java.util.Objects;

public class Task {
    private final String title;
    private final String category;
    private final TaskStatus status;
    private final int effort;

    public Task(String title, String category, TaskStatus status, int effort) {
        this.title = Objects.requireNonNull(title, "title");
        this.category = Objects.requireNonNull(category, "category");
        this.status = Objects.requireNonNull(status, "status");
        this.effort = effort;
    }

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public TaskStatus getStatus() { return status; }
    public int getEffort() { return effort; }

    @Override
    public String toString() {
        return "Task{" + title + ", " + category + ", " + status + ", " + effort + '}';
    }
}