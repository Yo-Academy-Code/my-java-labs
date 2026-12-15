package edu.course.lab04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChainedHashTableTest {

    @Test
    void collisionResolvedByChaining() {
        ChainedHashTable table = new ChainedHashTable(1);
        IssueId k1 = new IssueId("PRJ", 1);
        IssueId k2 = new IssueId("PRJ", 2);
        ProjectTask t1 = new ProjectTask("task 1");
        ProjectTask t2 = new ProjectTask("task 2");

        table.put(k1, t1);
        table.put(k2, t2);

        assertEquals(2, table.size());
        assertSame(t1, table.get(k1));
        assertSame(t2, table.get(k2));
    }

    @Test
    void removeFromChainDoesNotBreakOther() {
        ChainedHashTable table = new ChainedHashTable(1);
        IssueId k1 = new IssueId("PRJ", 1);
        IssueId k2 = new IssueId("PRJ", 2);
        ProjectTask t1 = new ProjectTask("task 1");
        ProjectTask t2 = new ProjectTask("task 2");

        table.put(k1, t1);
        table.put(k2, t2);

        assertSame(t1, table.remove(k1));
        assertEquals(1, table.size());
        assertNull(table.get(k1));
        assertSame(t2, table.get(k2));
        assertFalse(table.containsKey(k1));
        assertTrue(table.containsKey(k2));
    }

    @Test
    void equalKeyReplacesValueAndKeepsSize() {
        ChainedHashTable table = new ChainedHashTable();
        IssueId k1 = new IssueId("PRJ", 5);
        IssueId k2 = new IssueId("PRJ", 5);
        ProjectTask first = new ProjectTask("first");
        ProjectTask second = new ProjectTask("second");

        table.put(k1, first);
        table.put(k2, second);

        assertEquals(1, table.size());
        assertSame(second, table.get(k1));
        assertSame(second, table.get(k2));
    }

    @Test
    void basicOperations() {
        ChainedHashTable table = new ChainedHashTable();
        IssueId id = new IssueId("A", 1);
        ProjectTask task = new ProjectTask("task");

        assertEquals(0, table.size());
        assertFalse(table.containsKey(id));
        assertNull(table.get(id));

        table.put(id, task);
        assertTrue(table.containsKey(id));
        assertSame(task, table.get(id));
        assertEquals(1, table.size());

        assertSame(task, table.remove(id));
        assertNull(table.get(id));
        assertFalse(table.containsKey(id));
        assertEquals(0, table.size());
    }
}