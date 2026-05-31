package com.example;

import net.bytebuddy.jar.asm.ByteVector;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TaskManagerConcurrencyTest {

    @Test
    void test1() {
        TaskManager taskManager = new TaskManager();
        taskManager.addTask(new Task("init-task-1", 10, System.currentTimeMillis()));
        taskManager.addTask(new Task("init-task-2", 10, System.currentTimeMillis()));
        taskManager.addTask(new Task("init-task-3", 10, System.currentTimeMillis()));
        int readThreads = 10;
        int writeThreads = 2;
        int totalThreads = 12;
        ExecutorService executor = Executors.newFixedThreadPool(totalThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(totalThreads);
        AtomicInteger readErrorsCount = new AtomicInteger(0);
        AtomicInteger writeErrorsCount = new AtomicInteger(0);
        AtomicInteger successOperationsCount = new AtomicInteger(0);

        for (int i = 0; i < readThreads; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < 10; j++) {
                        Thread.sleep(100);
                        taskManager.getMostUrgentTask();
                        successOperationsCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    readErrorsCount.incrementAndGet();
                } finally {
                    finishLatch.countDown();
                }
            });
        }

        for (int i = 0; i < writeThreads; i++) {
            int finalI = i;
            Random rnd = new Random(5);
            executor.submit(() -> {
               try {
                   var threadName = "Thread-" + finalI;
                   startLatch.await();
                   for (int j = 0; j < 5; j++) {
                       Thread.sleep(300);
                       taskManager.addTask(new Task(threadName + "-" + j, rnd.nextInt() * 10, System.currentTimeMillis()));
                       successOperationsCount.incrementAndGet();
                   }
               } catch (Exception e) {
                   writeErrorsCount.incrementAndGet();
               } finally {
                   finishLatch.countDown();
               }
            });
        }

        startLatch.countDown();
        try {
            finishLatch.await();
            System.out.printf("Finished. %d success operations done%n", successOperationsCount.intValue());
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        executor.shutdown();

        var currentTasks = taskManager.getTasks();
        assertTrue(currentTasks.size() > 3);
        assertEquals(0, writeErrorsCount.intValue());
        assertEquals(0, readErrorsCount.intValue());
    }
}
