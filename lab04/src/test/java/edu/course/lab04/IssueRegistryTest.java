package edu.course.lab04;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class IssueRegistryTest {

    @Test
    void twoEqualKeysFindSameValue() {
        IssueRegistry reg = new IssueRegistry();
        IssueId written = new IssueId("PRJ", 1);
        IssueId lookedUp = new IssueId("PRJ", 1);

        assertNotSame(written, lookedUp);
        assertEquals(written, lookedUp);

        ProjectTask task = new ProjectTask("Fix bug");
        reg.put(written, task);

        assertSame(task, reg.get(lookedUp));
    }

    @Test
    void putWithEqualKeyReplacesValueAndKeepsSize() {
        IssueRegistry reg = new IssueRegistry();
        reg.put(new IssueId("PRJ", 5), new ProjectTask("first"));
        reg.put(new IssueId("PRJ", 5), new ProjectTask("second"));

        assertEquals(1, reg.size());
        assertEquals("second", reg.get(new IssueId("PRJ", 5)).getDescription());
    }

    @Test
    void collisionDoesNotMergeDifferentKeys() {
        final class CollidingId {
            final int fixedHash;
            final String label;
            
            CollidingId(int fixedHash, String label) {
                this.fixedHash = fixedHash;
                this.label = label;
            }
            
            @Override 
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof CollidingId)) return false;
                return label.equals(((CollidingId) o).label);
            }
            
            @Override 
            public int hashCode() { 
                return fixedHash; 
            }
        }

        CollidingId k1 = new CollidingId(42, "A");
        CollidingId k2 = new CollidingId(42, "B");
        assertEquals(k1.hashCode(), k2.hashCode());
        assertNotEquals(k1, k2);

        Map<CollidingId, String> map = new HashMap<>();
        map.put(k1, "value-A");
        map.put(k2, "value-B");

        assertEquals(2, map.size());
        assertEquals("value-A", map.get(k1));
        assertEquals("value-B", map.get(k2));
    }

    @Test
    void equalsWithNullOrDifferentTypeReturnsFalse() {
        IssueId id = new IssueId("PRJ", 7);
        assertFalse(id.equals(null));
        assertFalse(id.equals("PRJ-7"));
        assertFalse(id.equals(7));
    }

    @Test
    void operationsAddGetRemoveContainsSize() {
        IssueRegistry reg = new IssueRegistry();
        IssueId a = new IssueId("A", 1);
        IssueId b = new IssueId("B", 2);
        
        assertEquals(0, reg.size());
        reg.put(a, new ProjectTask("task A"));
        reg.put(b, new ProjectTask("task B"));
        assertEquals(2, reg.size());
        
        assertTrue(reg.contains(a));
        assertEquals("task A", reg.get(a).getDescription());

        assertNotNull(reg.remove(a));
        assertFalse(reg.contains(a));
        assertEquals(1, reg.size());
        assertNull(reg.get(a));
    }

    @Test
    void mutableKeyBreaksLookup() {
        final class MutableKey {
            int value;
            
            MutableKey(int v) { 
                value = v; 
            }
            
            @Override 
            public boolean equals(Object o) {
                return o instanceof MutableKey && ((MutableKey) o).value == value;
            }
            
            @Override 
            public int hashCode() { 
                return Integer.hashCode(value); 
            }
        }

        Map<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey(10);
        map.put(key, "data");
        
        assertEquals("data", map.get(key));

        key.value = 20; 

        assertNull(map.get(new MutableKey(10)), 
            "Поиск должен сломаться, так как ключ мутировал");
    }
}