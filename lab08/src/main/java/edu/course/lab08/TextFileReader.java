package edu.course.lab08;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TextFileReader {

    public FileStats read(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        int valid = 0;
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                valid++;
            }
        }
        return new FileStats(path.getFileName().toString(), valid);
    }
}