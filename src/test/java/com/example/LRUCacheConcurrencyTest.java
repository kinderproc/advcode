package com.example;

import org.junit.jupiter.api.Test;
import org.junit.platform.commons.util.ReflectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LRUCacheConcurrencyTest {

    @Test
    void test1() {
        System.out.println("Test started!");

        int totalTasks = 50_000;
        int readTasks = 10_0000;
        int writeTasks = 40_000;
        int poolThreads = 8;
        int capacity = 10;
        int keyValCount = 30;

        Map<Integer, Integer> keyValMap = new HashMap<>();
        for (int i = 0; i < keyValCount; i++) {
            keyValMap.put(i, i * 100);
        }

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(totalTasks);
        LRUCache sut = new LRUCache(capacity);

        try (ExecutorService executor = Executors.newFixedThreadPool(poolThreads)) {
            for (int i = 0; i < readTasks; i++) {
                executor.execute(() -> {
                    try {
                        startLatch.await();
                        int rndKey = ThreadLocalRandom.current().nextInt(keyValCount);
                        sut.get(rndKey);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            for (int i = 0; i < writeTasks; i++) {
                executor.execute(() -> {
                    try {
                        startLatch.await();
                        int rndKey = ThreadLocalRandom.current().nextInt(keyValCount);
                        sut.put(rndKey, keyValMap.get(rndKey));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            startLatch.countDown();
            try {
                finishLatch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println("Test finished!");
        }
    }
}