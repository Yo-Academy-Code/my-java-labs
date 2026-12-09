package edu.course.lab06;

import java.util.*;

public class TaskAnalytics {

    public static Map<String, Long> countByStatus(List<ProjectTask> tasks) {
        Map<String, Long> result = new HashMap<>();
        for (ProjectTask task : tasks) {
            result.merge(task.getStatus(), 1L, Long::sum);
        }
        return result;
    }

    public static Set<String> uniqueCategories(List<ProjectTask> tasks) {
        Set<String> categories = new HashSet<>();
        for (ProjectTask task : tasks) {
            categories.add(task.getCategory());
        }
        return categories;
    }

    public static List<ProjectTask> sortByEffortAndId(List<ProjectTask> tasks) {
        List<ProjectTask> sorted = new ArrayList<>(tasks);
        sorted.sort(new Comparator<ProjectTask>() {
            @Override
            public int compare(ProjectTask t1, ProjectTask t2) {
                int effortCompare = Integer.compare(t1.getEffort(), t2.getEffort());
                if (effortCompare != 0) {
                    return effortCompare;
                }
                return Long.compare(t1.getId(), t2.getId());
            }
        });
        return sorted;
    }
}