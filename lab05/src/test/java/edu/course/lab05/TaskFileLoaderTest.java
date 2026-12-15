package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskFileLoaderTest {

    private static final String HEADER = "id;title;category;estimatedHours;status";

    @TempDir
    Path tempDir;

    private final TaskFileLoader loader = new TaskFileLoader();

    private Path writeFile(String name, List<String> lines) throws IOException {
        Path file = tempDir.resolve(name);
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void loadsValidFile() throws IOException {
        Path file = writeFile("valid.txt", List.of(
                HEADER,
                "T-101;Prepare release;backend;8;READY",
                "T-102;Train model;ml;12;IN_PROGRESS"
        ));

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getTasks().size());
        assertEquals("T-101", result.getTasks().get(0).getId());
        assertEquals("Prepare release", result.getTasks().get(0).getTitle());
        assertEquals("backend", result.getTasks().get(0).getCategory());
        assertEquals(8, result.getTasks().get(0).getEstimatedHours());
        assertEquals(TaskStatus.READY, result.getTasks().get(0).getStatus());
    }

    @Test
    void loadsCyrillicText() throws IOException {
        Path file = writeFile("cyrillic.txt", List.of(
                HEADER,
                "T-201;Подготовить релиз;бэкенд;5;READY"
        ));

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals("Подготовить релиз", result.getTasks().get(0).getTitle());
        assertEquals("бэкенд", result.getTasks().get(0).getCategory());
    }

    @Test
    void emptyFieldIsReported() throws IOException {
        Path file = writeFile("empty.txt", List.of(
                HEADER,
                "T-301;;backend;8;READY"
        ));

        LoadResult result = loader.load(file);

        assertEquals(0, result.getTasks().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("title", result.getErrors().get(0).getField());
    }

    @Test
    void badNumberIsReported() throws IOException {
        Path file = writeFile("badnum.txt", List.of(
                HEADER,
                "T-401;Task;backend;abc;READY"
        ));

        LoadResult result = loader.load(file);

        assertEquals(0, result.getTasks().size());
        assertEquals(1, result.getErrors().size());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
    }

    @Test
    void unknownStatusIsReported() throws IOException {
        Path file = writeFile("badstatus.txt", List.of(
                HEADER,
                "T-501;Task;backend;8;BLOCKED"
        ));

        LoadResult result = loader.load(file);

        assertEquals(0, result.getTasks().size());
        assertEquals(1, result.getErrors().size());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void wrongColumnCountIsReported() throws IOException {
        Path file = writeFile("badcols.txt", List.of(
                HEADER,
                "T-601;Task;backend;8"
        ));

        LoadResult result = loader.load(file);

        assertEquals(0, result.getTasks().size());
        assertEquals(1, result.getErrors().size());
        assertEquals("row", result.getErrors().get(0).getField());
    }

    @Test
    void mixedValidAndInvalidLines() throws IOException {
        Path file = writeFile("mixed.txt", List.of(
                HEADER,
                "T-701;Good one;backend;8;READY",
                "T-702;;backend;8;READY",
                "T-703;Bad hours;backend;xyz;READY",
                "T-704;Good two;frontend;4;DONE"
        ));

        LoadResult result = loader.load(file);

        assertEquals(2, result.getTasks().size());
        assertEquals(2, result.getErrors().size());
        assertEquals("T-701", result.getTasks().get(0).getId());
        assertEquals("T-704", result.getTasks().get(1).getId());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals(4, result.getErrors().get(1).getLineNumber());
    }

    @Test
    void missingFileThrowsDataLoadingExceptionWithCause() {
        Path missing = tempDir.resolve("nope.txt");

        DataLoadingException ex = assertThrows(
                DataLoadingException.class,
                () -> loader.load(missing)
        );
        assertNotNull(ex.getCause());
    }
}