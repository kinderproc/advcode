package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Вам поступает непрерывный поток логов от разных сервисов.
 * Обрабатывать каждый лог по отдельности в БД — слишком дорого.
 * Вам нужно написать класс LogBatcher, который собирает логи в
 * пакеты по N штук ИЛИ сбрасывает их каждые T миллисекунд (что
 * наступит раньше), и отправляет их в базу данных через метод
 * flush(List<String> batch).
 */
public class LogBatcher {

    private final ScheduledExecutorService scheduler;
    // private final ExecutorService flushExecutor;
    private final int batchSize;
    private final DatabaseClient dbClient;
    private final List<String> buffer;

    // Конструктор принимает размер батча, таймаут и обработчик сброса в БД
    public LogBatcher(int batchSize, long timeoutMs, DatabaseClient dbClient) {
        if (batchSize < 1) {
            throw new IllegalArgumentException("Batch size must be positive");
        }
        if (timeoutMs < 1) {
            throw new IllegalArgumentException("timeoutMs size must be positive");
        }
        if (dbClient == null) {
            throw new IllegalArgumentException("Database client is null");
        }

        this.batchSize = batchSize;
        this.dbClient = dbClient;
        this.buffer = new ArrayList<>();
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        // this.flushExecutor = Executors.newSingleThreadExecutor();

        scheduler.scheduleAtFixedRate(
            this::flushByTimeout,
            timeoutMs,
            timeoutMs,
            TimeUnit.MILLISECONDS
        );
    }

    // Метод вызывается сотнями параллельных потоков-клиентов
    public void addLog(String log) {
        if (log == null || log.isBlank()) {
            // Здесь возможно логирование, но если таких кейзов будет много замусорятся логи
            return;
        }

        List<String> batch = null;
        synchronized (buffer) {
            buffer.add(log);
            if (buffer.size() >= batchSize) {
                batch = new ArrayList<>(buffer);
                buffer.clear();
            }
        }

        if (batch != null) {
            flush(batch);
        }
    }

    public void shutdown() {
        scheduler.shutdown();
        flushByTimeout();
        // flushExecutor.shutdown();
    }

    private void flushByTimeout() {
        List<String> batch = null;

        synchronized (buffer) {
            if (!buffer.isEmpty()) {
                batch = new ArrayList<>(buffer);
                buffer.clear();
            }
        }

        if (batch != null) {
            flush(batch);
        }
    }

    /**
     * @param batch
     */
    private void flush(List<String> batch) {
        // flushExecutor.execute(() -> {
            try {
                dbClient.flush(batch);
            } catch (Exception e) {
                // логирование ошибки/retry и т.д.
            }
        // });
    }

}
