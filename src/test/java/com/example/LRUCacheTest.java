package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LRUCacheTest {

    @Test
    void test1() {
        int capacity = 3;

        LRUCache cache = new LRUCache(capacity);
        cache.put(1, 100);
        cache.put(2, 200);
        cache.put(3, 300);
        cache.put(4, 400);

        assertEquals(-1, cache.get(1));
    }

    @Test
    void test2() {
        int capacity = 3;

        LRUCache cache = new LRUCache(capacity);
        cache.put(1, 100);
        cache.put(2, 200);
        cache.put(3, 300);
        assertEquals(100, cache.get(1));
        cache.put(4, 400);
        assertEquals(-1, cache.get(2));
    }
}