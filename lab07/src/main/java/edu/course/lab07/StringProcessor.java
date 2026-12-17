package edu.course.lab07;

import java.util.Comparator;
import java.util.List;

public class StringProcessor {

    public List<String> process(List<String> strings) {
        return strings.stream()
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}