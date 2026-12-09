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

    @TempDir
    Path tempDir;

    private final TaskFileLoader loader = new TaskFileLoader();
    private final String HEADER = "id;title;category;estimatedHours;status";

    @Test
    void shouldLoadValidFile() throws IOException {
        Path file = tempDir.resolve("valid.csv");
        Files.write(file, List.of(
                HEADER,
                "T-101;Prepare release;backend;8;READY",
                "T-102;Fix bug;frontend;2;IN_PROGRESS"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getTasks().size());
        assertEquals("Prepare release", result.getTasks().get(0).getTitle());
        assertEquals(TaskStatus.READY, result.getTasks().get(0).getStatus());
    }

    @Test
    void shouldSupportUnicode() throws IOException {
        Path file = tempDir.resolve("unicode.csv");
        Files.write(file, List.of(
                HEADER,
                "T-103;Подготовка релиза;бэкенд;8;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals("Подготовка релиза", result.getTasks().get(0).getTitle());
    }

    @Test
    void shouldReturnErrorForEmptyField() throws IOException {
        Path file = tempDir.resolve("empty_field.csv");
        Files.write(file, List.of(
                HEADER,
                "T-104;;backend;8;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getErrors().size());
        assertEquals("title", result.getErrors().get(0).getField());
    }

    @Test
    void shouldReturnErrorForInvalidNumber() throws IOException {
        Path file = tempDir.resolve("bad_number.csv");
        Files.write(file, List.of(
                HEADER,
                "T-105;Task;backend;eight;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getErrors().size());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
    }

    @Test
    void shouldReturnErrorForUnknownStatus() throws IOException {
        Path file = tempDir.resolve("bad_status.csv");
        Files.write(file, List.of(
                HEADER,
                "T-106;Task;backend;8;UNKNOWN"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getErrors().size());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void shouldReturnErrorForWrongColumnCount() throws IOException {
        Path file = tempDir.resolve("wrong_cols.csv");
        Files.write(file, List.of(
                HEADER,
                "T-107;Task;backend;8" 
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getErrors().size());
        assertEquals("columns", result.getErrors().get(0).getField());
    }

    @Test
    void shouldProcessValidAndInvalidLinesTogether() throws IOException {
        Path file = tempDir.resolve("mixed.csv");
        Files.write(file, List.of(
                HEADER,
                "T-108;Good Task;backend;5;READY",
                "T-109;Bad Task;backend;invalid;READY",
                "T-110;Another Good;frontend;3;DONE"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getTasks().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber()); 
    }

    @Test
    void shouldThrowExceptionForMissingFile() {
        Path missingFile = tempDir.resolve("not_exists.csv");
        
        DataLoadingException ex = assertThrows(DataLoadingException.class, 
            () -> loader.load(missingFile));
        
        assertNotNull(ex.getCause()); 
        assertTrue(ex.getMessage().contains("Cannot read file"));
    }

    @Test
    void shouldSupportQuotedFieldsWithSeparator() throws IOException {
        Path file = tempDir.resolve("quoted.csv");
        Files.write(file, List.of(
                HEADER,
                "T-111;\"Prepare; release\";backend;8;READY" 
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getTasks().size());
        assertEquals("Prepare; release", result.getTasks().get(0).getTitle());
    }
    
    @Test
    void preparationTaskTest() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);
        
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(3, lines.size());
        
        assertThrows(NumberFormatException.class, () -> {
            for (String line : lines) {
                Integer.parseInt(line);
            }
        });
    }
}