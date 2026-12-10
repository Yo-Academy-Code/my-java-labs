package edu.course.lab03;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DeadlinePriorityPolicy implements PriorityPolicy {
    @Override
    public int calculatePriority(ProjectTask task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }

        LocalDate deadline = task.getDeadline();
        if (deadline == null) {
            return 0;
        }

        LocalDate today = LocalDate.now();
        long daysUntilDeadline = ChronoUnit.DAYS.between(today, deadline);

        if (daysUntilDeadline <= 0) {
            return 1000;
        }

        return (int) (1000 - daysUntilDeadline);
    }
}