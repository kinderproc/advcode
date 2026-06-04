package com.example;

import java.util.HashMap;
import java.util.Map;

/**
 * Реализуйте структуру данных LRU (Least Recently Used) Cache фиксированного размера со следующими операциями:
 * LRUCache(int capacity) — инициализирует кэш указанной емкости (положительное число).
 * int get(int key) — возвращает значение ключа, если он есть в кэше. Если ключа нет, возвращает -1.
 * void put(int key, int value) — обновляет значение ключа, если он существует, либо добавляет пару «ключ-значение» в кэш. Если количество элементов превышает емкость, метод должен вытеснить самый давно не использовавшийся элемент.
 * Обе операции (get и put) должны работать за среднее время O(1)
 * Не используйте готовый класс LinkedHashMap. Реализуйте логику связывания элементов вручную через HashMap и собственный двусвязный список
 */
public class LRUCache {
    private int capacity;
    private Node head;
    private Node tail;
    private Map<Integer, Node> map;

    public LRUCache(int capacity) {
        this.capacity = capacity;
        map = new HashMap<>(capacity);
        head = new Node(0, 0);
        tail = new Node(0, 0);
        head.next = tail;
        tail.prev = head;
    }

    int get(int key) {
        Node node = map.get(key);
        if (node == null) return -1;
        remove(node);
        add(node);
        return node.value;
    }

    void put(int key, int value) {
        Node node = map.get(key);
        if (node == null) {
            if (map.size() == capacity) {
                Node lru = tail.prev;
                remove(lru);
                map.remove(lru.key);
            }
            Node newNode = new Node(key, value);
            add(newNode);
            map.put(key, newNode);
        } else {
            node.value = value;
            remove(node);
            add(node);
        }
    }

    private void remove (Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
    }

    private void add(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    public static class Node {
        int key;
        int value;
        Node prev;
        Node next;

        public Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }
}
