package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class Lab06Test {

    @Test
    public void testBox() {
        Box<String> stringBox = new Box<>("Hello");
        assertEquals("Hello", stringBox.get());

        Box<Integer> intBox = new Box<>(42);
        assertEquals(42, intBox.get());
    }

    @Test
    public void testStack() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());

        stack.push("A");
        stack.push("B");
        assertEquals(2, stack.size());
        assertEquals("B", stack.peek());
        assertEquals("B", stack.pop());
        assertEquals("A", stack.pop());
        assertTrue(stack.isEmpty());

        assertThrows(NoSuchElementException.class, stack::pop);
        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
    }

    @Test
    public void testAnalytics() {
        List<ProjectTask> tasks = List.of(
                new ProjectTask(1, "Task A", "Backend", "TODO", 5),
                new ProjectTask(2, "Task B", "Frontend", "DONE", 3),
                new ProjectTask(3, "Task C", "Backend", "TODO", 3)
        );

        Map<String, Long> statusCount = TaskAnalytics.countByStatus(tasks);
        assertEquals(2L, statusCount.get("TODO"));
        assertEquals(1L, statusCount.get("DONE"));

        Set<String> categories = TaskAnalytics.uniqueCategories(tasks);
        assertEquals(Set.of("Backend", "Frontend"), categories);

        List<ProjectTask> sorted = TaskAnalytics.sortByEffortAndId(tasks);
        assertEquals(3, sorted.size());
        assertEquals(2L, sorted.get(0).getId());
        assertEquals(3L, sorted.get(1).getId());
        assertEquals(1L, sorted.get(2).getId());

        assertEquals(1L, tasks.get(0).getId());
    }

    @Test
    public void testRepository() {
        Repository<Long, ProjectTask> repo = new Repository<>();
        ProjectTask task = new ProjectTask(1, "Task", "Cat", "TODO", 5);
        
        repo.save(1L, task);
        assertEquals(1, repo.size());
        assertTrue(repo.findById(1L).isPresent());
        assertEquals(task, repo.findById(1L).get());
        
        assertTrue(repo.delete(1L));
        assertFalse(repo.findById(1L).isPresent());
    }
}