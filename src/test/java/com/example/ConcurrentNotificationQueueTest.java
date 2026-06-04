package com.example;

import org.junit.jupiter.api.Test;
import org.mockito.internal.matchers.Not;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ConcurrentNotificationQueueTest {
    
    @Test
    void test1() {
        int threadCount = 4;
        int writersCount = 35;
        int readersCount = 15;
        NotificationQueue queue = new NotificationQueue(100);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishedLatch = new CountDownLatch(writersCount + readersCount);
        AtomicInteger readCount = new AtomicInteger();

        try(ExecutorService executorService = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < writersCount; i++) {
               int finalI = i;
               executorService.execute(() -> {
                   try {
                       startLatch.await();
                       queue.addNotification(new Notification("notification-" + finalI, System.currentTimeMillis()));
                   } catch (Exception e) {
                       // обработка
                   } finally {
                       finishedLatch.countDown();
                   }
               });
           }

            for (int i = 0; i < readersCount; i++) {
               executorService.execute(() -> {
                   try {
                       startLatch.await();
                       var notification = queue.getRandomNotification();
                       if (notification != null) {
                           readCount.incrementAndGet();
                       }
                   } catch (Exception e) {
                       // обработка
                   } finally {
                       finishedLatch.countDown();
                   }
               });
           }

           startLatch.countDown();

           try {
               finishedLatch.await();
           } catch (InterruptedException e) {
               Thread.currentThread().interrupt();
           }

           assertEquals(readersCount, readCount.get());
        }
    }
  
}