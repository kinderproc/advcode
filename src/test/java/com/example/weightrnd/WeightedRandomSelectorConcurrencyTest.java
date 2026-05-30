package com.example.weightrnd;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

class WeightedRandomSelectorConcurrencyTest {

    @Test
    void testRandomSelectorConcurrency() {
        // создаем селектор с коллекцией item-ов из нескольких элемента
        List<WeightedRandomSelector.Item<String>> items = List.of(
                new WeightedRandomSelector.Item<>("Hello", 10),
                new WeightedRandomSelector.Item<>("World", 20),
                new WeightedRandomSelector.Item<>("!", 30)
        );
        WeightedRandomSelector<String> selector = new WeightedRandomSelector<>(items, new Random());
        final int readThreadsCount = 10;
        final int writeThreadsCount = 3;
        final int totalThreadsCount = writeThreadsCount + readThreadsCount;

        // создаем ExecutorService для запуска нескольких потоков, в начале каждого потока
        try (ExecutorService executor = Executors.newFixedThreadPool(totalThreadsCount)) {
            CountDownLatch startLatch = new CountDownLatch(1);
            CountDownLatch finishLatch = new CountDownLatch(totalThreadsCount);
            AtomicInteger readErrorsCount = new AtomicInteger(0);
            AtomicInteger writeErrorsCount = new AtomicInteger(0);

            // запускаем N потоков на чтение
            for (int i = 0; i < readThreadsCount; i++) {
                executor.submit(() -> {
                    try {
                        startLatch.await();
                        for (int j = 0; j < 100; j++) {
                            Thread.sleep(10);
                            selector.getRandomElement();
                        }
                    } catch (Exception e) {
                        readErrorsCount.incrementAndGet();
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            // запускаем N потоков на запись
            for (int i = 0; i < writeThreadsCount; i++) {
                executor.submit(() -> {
                    try {
                        startLatch.await();
                        for (int j = 0; j < 30; j++) {
                            Thread.sleep(20);
                            selector.add("dummy", 1);
                        }
                    } catch (Exception e) {
                        writeErrorsCount.incrementAndGet();
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            // защелкиваем startCountDownLatch
            startLatch.countDown();

            // ожидаем finalCountDownLatch
            finishLatch.await();


            // проверяем, что чтения прошли без ошибок
            int readErrCount = readErrorsCount.get();
            assertEquals(0, readErrCount, "Было %d ошибок чтения".formatted(readErrCount));
            // проверяем, что запись прошла без ошибок
            int writeErrCount = writeErrorsCount.get();
            assertEquals(0, writeErrCount, "Было %d ошибок записи".formatted(writeErrCount));
            assertTrue(selector.getItems().size() > 3);

            // првоеряем, что элементы были дбавлены
        } catch (InterruptedException e) {
            System.out.println("Непредвиденная ошибка потоковой обработки");
        }
    }
}
