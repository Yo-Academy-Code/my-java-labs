package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
    private final TaskFunction<Integer, Integer> square = x -> x * x;

    @Test
    void emptyInput() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> seq = processor.processSequentially(List.of(), square);
            List<TaskResult<Integer>> conc = processor.processConcurrently(List.of(), square, executor);
            assertTrue(seq.isEmpty());
            assertTrue(conc.isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void severalSuccessfulTasksSequential() {
        List<TaskResult<Integer>> results =
                processor.processSequentially(List.of(1, 2, 3), square);

        assertEquals(3, results.size());
        for (int i = 0; i < 3; i++) {
            assertTrue(results.get(i).isSuccess());
            assertEquals(i, results.get(i).index());
            assertEquals((i + 1) * (i + 1), results.get(i).value());
        }
    }

    @Test
    void severalSuccessfulTasksConcurrent() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 2, 3), square, executor);

            assertEquals(3, results.size());
            for (int i = 0; i < 3; i++) {
                assertTrue(results.get(i).isSuccess());
                assertEquals(i, results.get(i).index());
                assertEquals((i + 1) * (i + 1), results.get(i).value());
            }
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void orderPreservedWithDifferentCompletionTimes() throws InterruptedException {
        TaskFunction<Integer, String> slowFirst = x -> {
            if (x == 0) {
                long end = System.nanoTime() + 50_000_000L;
                while (System.nanoTime() < end) {
                    // busy wait без Thread.sleep
                }
            }
            return "v" + x;
        };

        BatchProcessor<Integer, String> stringProcessor = new BatchProcessor<>();

        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<String>> results =
                    stringProcessor.processConcurrently(List.of(0, 1, 2), slowFirst, executor);

            assertEquals(3, results.size());
            assertEquals(0, results.get(0).index());
            assertEquals("v0", results.get(0).value());
            assertEquals(1, results.get(1).index());
            assertEquals("v1", results.get(1).value());
            assertEquals(2, results.get(2).index());
            assertEquals("v2", results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void oneFailingTaskDoesNotDestroyOthers() throws InterruptedException {
        TaskFunction<Integer, Integer> failing = x -> {
            if (x == 2) {
                throw new IllegalStateException("bad element");
            }
            return x;
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 2, 3), failing, executor);

            assertEquals(3, results.size());
            assertTrue(results.get(0).isSuccess());
            assertEquals(1, results.get(0).value());

            assertFalse(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            assertNotNull(results.get(1).error());
            assertTrue(results.get(1).error() instanceof IllegalStateException);

            assertTrue(results.get(2).isSuccess());
            assertEquals(3, results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void inputListIsNotModified() throws InterruptedException {
        List<Integer> input = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> snapshot = List.copyOf(input);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processSequentially(input, square);
            processor.processConcurrently(input, square, executor);
            assertEquals(snapshot, input);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void executorIsShutdownByOwner() throws InterruptedException {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            processor.processConcurrently(List.of(1, 2), square, executor);
            assertFalse(executor.isShutdown(), "BatchProcessor не должен закрывать чужой executor");
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
    }
}