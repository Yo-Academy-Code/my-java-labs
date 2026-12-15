package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {

    private static final String EXPECTED_HEADER =
            "id;title;category;estimatedHours;status";
    private static final int EXPECTED_FIELDS = 5;

    public LoadResult load(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        List<Task> tasks = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        if (lines.isEmpty()) {
            errors.add(new ValidationError(1, "header", "File is empty"));
            return new LoadResult(tasks, errors);
        }

        String header = lines.get(0);
        if (!EXPECTED_HEADER.equals(header.trim())) {
            errors.add(new ValidationError(1, "header",
                    "Expected header '" + EXPECTED_HEADER + "' but was '" + header + "'"));
            return new LoadResult(tasks, errors);
        }

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            parseLine(line, lineNumber, tasks, errors);
        }

        return new LoadResult(tasks, errors);
    }

    private void parseLine(String line, int lineNumber,
                           List<Task> tasks, List<ValidationError> errors) {
        String[] parts = line.split(";", -1);
        if (parts.length != EXPECTED_FIELDS) {
            errors.add(new ValidationError(lineNumber, "row",
                    "Expected " + EXPECTED_FIELDS + " fields but got " + parts.length));
            return;
        }

        String id = parts[0].trim();
        String title = parts[1].trim();
        String category = parts[2].trim();
        String hoursRaw = parts[3].trim();
        String statusRaw = parts[4].trim();

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "Empty id"));
            return;
        }
        if (title.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "title", "Empty title"));
            return;
        }
        if (category.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "category", "Empty category"));
            return;
        }

        int hours;
        try {
            hours = Integer.parseInt(hoursRaw);
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(lineNumber, "estimatedHours",
                    "Not a number: '" + hoursRaw + "'"));
            return;
        }
        if (hours <= 0) {
            errors.add(new ValidationError(lineNumber, "estimatedHours",
                    "Must be positive but was " + hours));
            return;
        }

        TaskStatus status;
        try {
            status = TaskStatus.valueOf(statusRaw);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "status",
                    "Unknown status: '" + statusRaw + "'"));
            return;
        }

        tasks.add(new Task(id, title, category, hours, status));
    }
}