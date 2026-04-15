package com.example.lru;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.time.Duration;
import java.util.concurrent.locks.ReentrantLock;

/**
 * LRU Cache с поддержкой TTL.
 *
 * - При вызове get() элемент перемещается в "конец" (самый свежий)
 * - При вызове put() если кэш полон — удаляется самый старый элемент
 * - Элементы с истёкшим TTL считаются отсутствующими
 * - Потокобезопасность обязательна
 */
public class LRUCache<K, V> {

    private final int maxSize;
    private final Duration defaultTtl;
    private final Map<K, Node<K, V>> map = new HashMap<>();
    private final Node<K, V> tail;
    private final Node<K, V> head;
    private final Clock clock;
    private final ReentrantLock lock;

    /**
     * @param maxSize максимальное количество элементов
     * @param defaultTtl TTL по умолчанию
     */
    public LRUCache(int maxSize, Duration defaultTtl) {
        this(maxSize, defaultTtl, Clock.systemUTC());
    }

    LRUCache(int maxSize, Duration defaultTtl, Clock clock) {
        if (maxSize <= 0) throw new IllegalArgumentException("Max size must be positive");
        if (defaultTtl == null) throw new IllegalArgumentException("Default ttl is not defined");
        if (defaultTtl.isZero() || defaultTtl.isNegative()) throw new IllegalArgumentException("Default ttl must be positive");
        if (clock == null) throw new IllegalArgumentException("Clock is not defined");

        this.maxSize = maxSize;
        this.defaultTtl = defaultTtl;
        this.clock = clock;
        this.head = new Node<>();
        this.tail = new Node<>();
        this.lock = new ReentrantLock();
        head.next = tail;
        tail.prev = head;
    }

    /** Получить значение. Если элемент истёк или отсутствует — Optional.empty() */
    public Optional<V> get(K key) {
        lock.lock();
        try {
            if (key == null) return Optional.empty();

            var node = map.get(key);

            if (node == null) return Optional.empty();
            var now = clock.instant();
            if (!now.isBefore(node.expiredAt)) {
                delete(node);
                return Optional.empty();
            }

            moveToTail(node);

            return Optional.of(node.data);
        } finally {
            lock.unlock();
        }
    }

    /** Положить значение с дефолтным TTL */
    public void put(K key, V value) {
        put(key, value, defaultTtl);
    }

    /** Положить значение с кастомным TTL */
    public void put(K key, V value, Duration ttl) {
        lock.lock();
        try {
            if (key == null) throw new IllegalArgumentException("Key is null");
            if (value == null) throw new IllegalArgumentException("Value is null");
            if (ttl == null) throw new IllegalArgumentException("Ttl is not defined");
            if (ttl.isZero() || ttl.isNegative()) throw new IllegalArgumentException("Ttl must be positive");

            var node = map.get(key);
            var now = clock.instant();
            if (node == null) {
                // Тут компромисс - либо удаляем все expired при добавлении,
                // тогда put уже не гарантирует всегда O(1). Либо удаляем по
                // одному в get, но тогда expired могут жить в кэше долго и
                // занимать место.
                deleteExpired();
                if (map.size() >= maxSize) {
                    delete(head.next);
                }
                add(key, value, now.plus(ttl));
            } else {
                if (now.isBefore(node.expiredAt)) {
                    update(node, value, ttl, now);
                } else {
                    delete(node);
                    add(key, value, now.plus(ttl));
                }

            }
        } finally {
            lock.unlock();
        }
    }

    /** Удалить элемент */
    public boolean remove(K key) {
        lock.lock();
        try {
            var node = map.get(key);
            if (node != null) {
                delete(node);
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    /** Количество валидных (не истёкших) элементов */
    public int size() {
        lock.lock();
        try {
            // тут могут быть два варианта - просто возвращаем количество валидных элементов
            // var now = clock.instant();
            // return (int) map.values().stream()
            //     .filter(node -> now.isBefore(node.expiredAt))
            //     .count();
            // удаляем невалидные и возвращаем элемент мапы
            deleteExpired();
            return map.size();
        } finally {
            lock.unlock();
        }
    }

    private void unlink(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
    }

    private void delete(Node<K, V> node) {
        unlink(node);
        map.remove(node.key);
    }

    private void deleteExpired() {
        var node = head.next;
        var now = clock.instant();
        while (node != tail) {
            var next = node.next;
            if (!now.isBefore(node.expiredAt)) {
                delete(node);
            }
            node = next;
        }
    }

    private void add(K key, V val, Instant expiredAt) {
        var node = new Node<>(key, val, expiredAt);
        insert(node);
        map.put(key, node);
    }

    private void update(Node<K,V> node, V value, Duration ttl, Instant now) {
        node.data = value;
        node.expiredAt = now.plus(ttl);
        unlink(node);
        insert(node);
    }

    private void insert(Node<K,V> node) {
        var last = tail.prev;
        last.next = node;
        node.prev = last;
        node.next = tail;
        tail.prev = node;
    }

    private void moveToTail(Node<K, V> node) {
        if (node.next != tail) {
            // remove from old position
            unlink(node);
            // put to the tail
            var last = tail.prev;
            node.next = tail;
            node.prev = last;
            tail.prev = node;
            last.next = node;
        }
    }

    private static class Node<K, V> {
        K key;
        V data;
        Instant expiredAt;
        Node<K, V> prev;
        Node<K, V> next;

        public Node() {
        }

        Node(K key, V data, Instant expiredAt) {
            this.key = key;
            this.data = data;
            this.expiredAt = expiredAt;
        }
    }
}
