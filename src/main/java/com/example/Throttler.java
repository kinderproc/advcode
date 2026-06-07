package com.example;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Throttler {

    private final BlockingQueue<Object> queue;
    private final ScheduledExecutorService worker;

    public Throttler(double rate, int capacity) {
        this.queue = new ArrayBlockingQueue<>(capacity);
        long timeoutMs = (long) (1000 / rate);
        for (int i = 0; i < capacity; i++) {
            queue.offer(new Object());
        }
        this.worker = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r);
            thread.setDaemon(true);
            return thread;
        });
        worker.scheduleAtFixedRate(
            () -> queue.offer(new Object()),
            timeoutMs,
            timeoutMs,
            TimeUnit.MILLISECONDS
        );
    }

    public void throttle() throws InterruptedException {
        queue.take();
    }

    public void stop() {
        worker.shutdown();
    }
}
