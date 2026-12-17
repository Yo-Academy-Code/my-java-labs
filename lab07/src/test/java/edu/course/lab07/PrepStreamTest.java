package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PrepStreamTest {

    @Test
    void preparatoryTask() {
        List<String> source = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copy = new ArrayList<>(source);

        List<String> result = source.stream()
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copy, source);
    }
}