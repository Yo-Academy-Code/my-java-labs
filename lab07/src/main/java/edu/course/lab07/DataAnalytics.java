package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {

    public List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        return tasks.stream()
                .filter(t -> t.getStatus() == status)
                .toList();
    }

    public List<String> normalizedCategories(List<Task> tasks) {
        return tasks.stream()
                .map(Task::getCategory)
                .map(String::trim)
                .map(String::toUpperCase)
                .distinct()
                .sorted()
                .toList();
    }

    public Map<String, Long> countByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        Task::getCategory,
                        Collectors.counting()));
    }

    public Optional<Task> maxEffortTask(List<Task> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(Task::getEffort));
    }

    public List<Task> sortedByCategoryAndEffort(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator
                        .comparing(Task::getCategory)
                        .thenComparingInt(Task::getEffort))
                .toList();
    }
}