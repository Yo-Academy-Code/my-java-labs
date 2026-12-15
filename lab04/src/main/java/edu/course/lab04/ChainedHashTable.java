package edu.course.lab04;

import java.util.Objects;

public final class ChainedHashTable {

    private static final class Node {
        final IssueId key;
        ProjectTask value;
        Node next;

        Node(IssueId key, ProjectTask value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node[] buckets;
    private int size;

    public ChainedHashTable() {
        this(16);
    }

    public ChainedHashTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.buckets = new Node[capacity];
    }

    private int index(IssueId key) {
        return Math.floorMod(key.hashCode(), buckets.length);
    }

    public void put(IssueId key, ProjectTask value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        int idx = index(key);
        for (Node n = buckets[idx]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                n.value = value;
                return;
            }
        }
        buckets[idx] = new Node(key, value, buckets[idx]);
        size++;
    }

    public ProjectTask get(IssueId key) {
        Objects.requireNonNull(key);
        int idx = index(key);
        for (Node n = buckets[idx]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                return n.value;
            }
        }
        return null;
    }

    public ProjectTask remove(IssueId key) {
        Objects.requireNonNull(key);
        int idx = index(key);
        Node prev = null;
        for (Node n = buckets[idx]; n != null; prev = n, n = n.next) {
            if (n.key.equals(key)) {
                if (prev == null) {
                    buckets[idx] = n.next;
                } else {
                    prev.next = n.next;
                }
                size--;
                return n.value;
            }
        }
        return null;
    }

    public boolean containsKey(IssueId key) {
        Objects.requireNonNull(key);
        return get(key) != null;
    }

    public int size() {
        return size;
    }
}