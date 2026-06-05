package com.example;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class LogBatcherConcurrentTest {

    @Test
    void test1() {
        DatabaseClient dbClient = Mockito.mock(DatabaseClient.class);
        int batchSize = 10;
        long timeoutMs = 1000;
        int tasksCount = 10000;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(tasksCount);

        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            LogBatcher batcher = new LogBatcher(batchSize, timeoutMs, dbClient);

            for (int i = 0; i < tasksCount; i++) {
                int finalI = i;
                executor.execute(() -> {
                    try {
                        startLatch.await();
                        batcher.addLog("Logging iteration #" + finalI);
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

            verify(dbClient, atLeast(10)).flush(any());

            batcher.shutdown();
        }
    }

}