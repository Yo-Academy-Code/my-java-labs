package edu.course.lab06;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class Repository<ID, T> {
    private final Map<ID, T> storage = new LinkedHashMap<>();

    public void save(ID id, T entity) {
        if (id == null || entity == null) {
            throw new IllegalArgumentException("ID and entity must not be null");
        }
        storage.put(id, entity);
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    public boolean delete(ID id) {
        return storage.remove(id) != null;
    }

    public int size() {
        return storage.size();
    }

    public Map<ID, T> findAll() {
        return new LinkedHashMap<>(storage);
    }
}