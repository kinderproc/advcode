package com.example;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 *Необходимо реализовать класс BoundedBlockingQueue со следующими методами:
 * BoundedBlockingQueue(int capacity) — конструктор, инициализирует очередь с максимальной емкостью capacity.
 * void enqueue(int element) — добавляет элемент в конец очереди. Если очередь заполнена, вызывающий поток блокируется до тех пор,
 *                             пока не освободится место.
 * int dequeue() — удаляет и возвращает элемент из начала очереди.
 *                 Если очередь пуста, вызывающий поток блокируется до тех пор, пока не появится элемент.
 * int size() — возвращает текущее количество элементов в очереди.
 */
public class BoundedBlockingQueue {

    private final Queue<Integer> queue;
    private final Semaphore emptySlots;
    private final Semaphore fullSlots;
    private final Lock lock;

    public BoundedBlockingQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }

        queue = new LinkedList<>();
        emptySlots = new Semaphore(capacity);
        fullSlots = new Semaphore(0);
        lock = new ReentrantLock();
    }

    void enqueue(int element) throws InterruptedException {
        emptySlots.acquire();
        lock.lockInterruptibly();
        try {
            queue.add(element);
        } finally {
            lock.unlock();
        }
        fullSlots.release();
    }

    int dequeue() throws InterruptedException {
        fullSlots.acquire();
        lock.lockInterruptibly();
        int result;
        try {
            result = queue.poll();
        } finally {
            lock.unlock();
        }
        emptySlots.release();
        return result;
    }

    int size() {
        lock.lock();
        try {
            return queue.size();
        } finally {
            lock.unlock();
        }
    }
}
