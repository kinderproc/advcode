package com.example;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoundedBlockingQueueConcurrencyTest {

    @Test
    void test1() throws InterruptedException {
        int readTasks = 50;
        int writeTasks = 50;
        int totalTasks = readTasks + writeTasks;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(totalTasks);
        BoundedBlockingQueue queue = new BoundedBlockingQueue(30);
        try (ExecutorService executor = Executors.newCachedThreadPool()) {
            for (int i = 0; i < readTasks; i++) {
                executor.execute(() -> {
                    try {
                        startLatch.await();
                        int val = queue.dequeue();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            for (int i = 0; i < writeTasks; i++) {
                int finalI = i;
                executor.execute(() -> {
                    try {
                        startLatch.await();
                        queue.enqueue(finalI);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            startLatch.countDown();
            finishLatch.await();
        }

        assertEquals(0, queue.size());
    }
}