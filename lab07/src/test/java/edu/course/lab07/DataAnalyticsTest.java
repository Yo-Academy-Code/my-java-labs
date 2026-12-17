package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private List<Task> sample() {
        return List.of(
                new Task("Fix bug", "backend", TaskStatus.TODO, 5),
                new Task("Write docs", " docs ", TaskStatus.DONE, 2),
                new Task("Add API", "backend", TaskStatus.IN_PROGRESS, 8),
                new Task("Refactor", "BACKEND", TaskStatus.DONE, 5),
                new Task("Setup CI", "devops", TaskStatus.TODO, 3)
        );
    }

    @Test
    void filterByStatus_emptyList() {
        assertTrue(analytics.filterByStatus(List.of(), TaskStatus.TODO).isEmpty());
    }

    @Test
    void filterByStatus_singleElement() {
        Task t = new Task("A", "cat", TaskStatus.DONE, 1);
        List<Task> res = analytics.filterByStatus(List.of(t), TaskStatus.DONE);
        assertEquals(1, res.size());
        assertEquals("A", res.get(0).getTitle());
    }

    @Test
    void filterByStatus_multipleStatuses() {
        List<Task> res = analytics.filterByStatus(sample(), TaskStatus.DONE);
        assertEquals(2, res.size());
        assertTrue(res.stream().allMatch(t -> t.getStatus() == TaskStatus.DONE));
    }

    @Test
    void normalizedCategories_emptyList() {
        assertTrue(analytics.normalizedCategories(List.of()).isEmpty());
    }

    @Test
    void normalizedCategories_normalizesTrimsAndSorts() {
        List<String> res = analytics.normalizedCategories(sample());
        assertEquals(List.of("BACKEND", "DEVOPS", "DOCS"), res);
    }

    @Test
    void countByCategory_emptyList() {
        assertTrue(analytics.countByCategory(List.of()).isEmpty());
    }

    @Test
    void countByCategory_multipleGroups() {
        Map<String, Long> res = analytics.countByCategory(sample());
        assertEquals(2L, res.get("backend"));
        assertEquals(1L, res.get(" docs "));
        assertEquals(1L, res.get("BACKEND"));
        assertEquals(1L, res.get("devops"));
    }

    @Test
    void maxEffortTask_emptyList() {
        Optional<Task> res = analytics.maxEffortTask(List.of());
        assertTrue(res.isEmpty());
    }

    @Test
    void maxEffortTask_singleElement() {
        Task t = new Task("A", "cat", TaskStatus.TODO, 7);
        assertEquals(7, analytics.maxEffortTask(List.of(t)).orElseThrow().getEffort());
    }

    @Test
    void maxEffortTask_returnsMax() {
        Task max = analytics.maxEffortTask(sample()).orElseThrow();
        assertEquals("Add API", max.getTitle());
        assertEquals(8, max.getEffort());
    }

    @Test
    void sortedByCategoryAndEffort_emptyList() {
        assertTrue(analytics.sortedByCategoryAndEffort(List.of()).isEmpty());
    }

    @Test
    void sortedByCategoryAndEffort_tiesOnPrimaryKey() {
        List<Task> res = analytics.sortedByCategoryAndEffort(sample());
        assertEquals(" docs ", res.get(0).getCategory());
        assertEquals("BACKEND", res.get(1).getCategory());
        assertEquals("backend", res.get(2).getCategory());
        assertEquals(5, res.get(2).getEffort());
        assertEquals("backend", res.get(3).getCategory());
        assertEquals(8, res.get(3).getEffort());
        assertEquals("devops", res.get(4).getCategory());
    }

    @Test
    void inputListIsNotModified() {
        List<Task> input = new ArrayList<>(sample());
        List<Task> copy = new ArrayList<>(input);

        analytics.filterByStatus(input, TaskStatus.TODO);
        analytics.normalizedCategories(input);
        analytics.countByCategory(input);
        analytics.maxEffortTask(input);
        analytics.sortedByCategoryAndEffort(input);

        assertEquals(copy, input);
    }
}