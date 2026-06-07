package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoundedBlockingQueueTest {

    @Test
    void test1() throws InterruptedException {
        int capacity = 10;
        BoundedBlockingQueue queue = new BoundedBlockingQueue(capacity);

        for (int i = 0; i < 10; i++) {
            queue.enqueue(i);
        }

        assertEquals(capacity, queue.size());

        for (int i = 0; i < 5; i++) {
            queue.dequeue();
        }

        assertEquals(5, queue.size());
    }

    @Test
    void test2() {
        assertThrows(IllegalArgumentException.class, () -> new BoundedBlockingQueue(-1));
        assertThrows(IllegalArgumentException.class, () -> new BoundedBlockingQueue(0));
    }
}