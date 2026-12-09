package edu.course.lab05;

import java.util.ArrayList;
import java.util.List;

public final class LoadResult {
    private final List<Task> tasks;
    private final List<ValidationError> errors;

    public LoadResult() {
        this.tasks = new ArrayList<>();
        this.errors = new ArrayList<>();
    }

    public List<Task> getTasks() { return tasks; }
    public List<ValidationError> getErrors() { return errors; }
    
    public void addTask(Task task) { this.tasks.add(task); }
    public void addError(ValidationError error) { this.errors.add(error); }
}