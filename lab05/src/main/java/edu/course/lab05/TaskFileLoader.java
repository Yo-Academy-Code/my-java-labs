package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TaskFileLoader {

    public LoadResult load(Path path) {
        LoadResult result = new LoadResult();
        List<String> lines;

        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read file: " + path, e);
        }

        if (lines.isEmpty()) {
            return result; 
        }

        String header = lines.get(0);
        String[] headerCols = splitLine(header); 
        if (headerCols.length != 5 || 
            !headerCols[0].trim().equals("id") || 
            !headerCols[1].trim().equals("title")) {
            throw new DataLoadingException("Invalid header format in " + path, null);
        }

        // 3. Обработка строк
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) continue; 

            int lineNumber = i + 1; 
            
            try {
                Task task = parseLine(line, lineNumber, result);
                if (task != null) {
                    result.addTask(task);
                }
            } catch (Exception e) {
                result.addError(new ValidationError(lineNumber, "unknown", "Unexpected error: " + e.getMessage()));
            }
        }
        
        return result;
    }

    private Task parseLine(String line, int lineNumber, LoadResult result) {
        String[] parts = splitLine(line);

        if (parts.length != 5) {
            result.addError(new ValidationError(lineNumber, "columns", "Expected 5 columns, got " + parts.length));
            return null;
        }

        String id = parts[0].trim();
        String title = parts[1].trim();
        String category = parts[2].trim();
        String hoursStr = parts[3].trim();
        String statusStr = parts[4].trim();

        if (id.isEmpty()) {
            result.addError(new ValidationError(lineNumber, "id", "ID cannot be empty"));
            return null;
        }
        if (title.isEmpty()) {
            result.addError(new ValidationError(lineNumber, "title", "Title cannot be empty"));
            return null;
        }

        int hours;
        try {
            hours = Integer.parseInt(hoursStr);
            if (hours < 0) {
                result.addError(new ValidationError(lineNumber, "estimatedHours", "Hours cannot be negative"));
                return null;
            }
        } catch (NumberFormatException e) {
            result.addError(new ValidationError(lineNumber, "estimatedHours", "Invalid number: " + hoursStr));
            return null;
        }

        TaskStatus status;
        try {
            status = TaskStatus.valueOf(statusStr);
        } catch (IllegalArgumentException e) {
            result.addError(new ValidationError(lineNumber, "status", "Unknown status: " + statusStr));
            return null;
        }

        return new Task(id, title, category, hours, status);
    }


    private String[] splitLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ';' && !inQuotes) {
                tokens.add(current.toString());
                current.setLength(0); 
            } else {
                current.append(c);
            }
        }
        tokens.add(current.toString()); 

        return tokens.toArray(new String[0]);
    }
}