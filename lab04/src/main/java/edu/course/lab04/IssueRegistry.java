package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class IssueRegistry {
    private final Map<IssueId, ProjectTask> storage = new HashMap<>();

    public void put(IssueId id, ProjectTask task) {
        storage.put(Objects.requireNonNull(id), Objects.requireNonNull(task));
    }

    public ProjectTask get(IssueId id) {
        return storage.get(id);
    }

    public ProjectTask remove(IssueId id) {
        return storage.remove(id);
    }

    public boolean contains(IssueId id) {
        return storage.containsKey(id);
    }

    public int size() {
        return storage.size();
    }
}