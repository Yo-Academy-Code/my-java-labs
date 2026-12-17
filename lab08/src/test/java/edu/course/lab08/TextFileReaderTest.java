package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class TextFileReaderTest {

    private final TextFileReader reader = new TextFileReader();
    private final BatchProcessor<Path, FileStats> processor = new BatchProcessor<>();

    @Test
    void readsSeveralFilesConcurrently(@TempDir Path dir) throws Exception {
        Path f1 = dir.resolve("a.txt");
        Path f2 = dir.resolve("b.txt");
        Path missing = dir.resolve("missing.txt");

        Files.writeString(f1, "one\ntwo\n# comment\n\n");
        Files.writeString(f2, "alpha\nbeta\ngamma\n");

        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<TaskResult<FileStats>> results;
        try {
            results = processor.processConcurrently(
                    List.of(f1, f2, missing),
                    reader::read,
                    executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(3, results.size());

        assertTrue(results.get(0).isSuccess());
        assertEquals(0, results.get(0).index());
        assertEquals("a.txt", results.get(0).value().fileName());
        assertEquals(2, results.get(0).value().validRecords());

        assertTrue(results.get(1).isSuccess());
        assertEquals(1, results.get(1).index());
        assertEquals("b.txt", results.get(1).value().fileName());
        assertEquals(3, results.get(1).value().validRecords());

        assertFalse(results.get(2).isSuccess());
        assertEquals(2, results.get(2).index());
        assertNotNull(results.get(2).error());
        assertTrue(results.get(2).error() instanceof IOException);
    }

    @Test
    void emptyBatchReturnsEmptyList() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<FileStats>> results =
                    processor.processConcurrently(List.of(), reader::read, executor);
            assertTrue(results.isEmpty());
        } finally {
            executor.shutdown();
        }
    }
}