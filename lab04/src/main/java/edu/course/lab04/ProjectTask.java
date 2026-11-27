package edu.course.lab04;

import java.util.Objects;

public final class ProjectTask {
    private final String description;

    public ProjectTask(String description) {
        this.description = Objects.requireNonNull(description);
    }

    public String getDescription() { return description; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return description.equals(((ProjectTask) o).description);
    }

    @Override
    public int hashCode() { return Objects.hash(description); }

    @Override
    public String toString() { return "ProjectTask{" + description + "}"; }
}