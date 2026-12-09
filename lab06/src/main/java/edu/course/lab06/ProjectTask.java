package edu.course.lab06;

import java.util.Objects;

public class ProjectTask {
    private final long id;
    private final String title;
    private final String category;
    private final String status;
    private final int effort;

    public ProjectTask(long id, String title, String category, String status, int effort) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.status = status;
        this.effort = effort;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getStatus() { return status; }
    public int getEffort() { return effort; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProjectTask that = (ProjectTask) o;
        return id == that.id &&
               effort == that.effort &&
               Objects.equals(title, that.title) &&
               Objects.equals(category, that.category) &&
               Objects.equals(status, that.status);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, category, status, effort);
    }
}