package edu.course.lab04;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void lookupByEqualIsbnInHashMap() {
        Book key1 = new Book("978-3-16-148410-0", "Original Title");
        Book key2 = new Book("978-3-16-148410-0", "Another printing");

        Map<Book, String> map = new HashMap<>();
        map.put(key1, "stored value");

        assertEquals("stored value", map.get(key2), 
            "HashMap должен найти значение по экземпляру с тем же ISBN");
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        Book a = new Book("111", "A");
        Book b = new Book("222", "B");
        
        assertNotEquals(a, b);
        assertFalse(a.equals(b));
    }
}