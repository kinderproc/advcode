package com.example;

import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * Нужно реализовать простую систему нотификаций на сайте с методами получения последней и случайной нотификации.
 *
 * Требования к решению
 * Реализуйте класс NotificationQueue, который будет представлять собой очередь из объектов Notification. Каждый Notification имеет свой текст и время создания.
 * Реализуйте метод addNotification(Notification notification), который добавляет нотификацию в конец очереди
 * Реализуйте метод popNotification(), который возвращает и удаляет первый элемент в очереди
 * Реализуйте метод getRandomNotification(), который возвращает случайную нотификацию из очереди.
 * Все созданные методы должны пройти юнит-тесты.
 *
 * Пример использования
 * NotificationQueue queue = new NotificationQueue();
 *
 * Notification notification1 = new Notification("Первая нотификация", new Date());
 * Notification notification2 = new Notification("Вторая нотификация", new Date());
 * Notification notification3 = new Notification("Третья нотификация", new Date());
 *
 * queue.addNotification(notification1);
 * queue.addNotification(notification2);
 * queue.addNotification(notification3);
 *
 * queue.popNotification(); // "Первая нотификация"
 * Notification randomNotification = queue.getRandomNotification();
 */
public class NotificationQueue {

    private final Random rnd = new Random();
    private final ArrayBlockingQueue<Notification> queue;

    public NotificationQueue(int capacity) {
        queue = new ArrayBlockingQueue<>(capacity);
    }

    public void addNotification(Notification notification) {
        if (notification == null) throw new IllegalArgumentException("Notification is null");
        try {
            queue.put(notification);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public Notification popNotification() {
        try {
            return queue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public Notification getRandomNotification() {
        Notification[] arr = queue.toArray(new Notification[0]);
        var idx = rnd.nextInt(arr.length);
        return arr[idx];
    }
}
