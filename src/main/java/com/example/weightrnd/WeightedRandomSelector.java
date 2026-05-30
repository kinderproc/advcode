package com.example.weightrnd;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class WeightedRandomSelector<V> {

    // Внутренний класс для хранения элемента
    public record Item<T>(T value, int weight) {
    }

    private record SelectorSnapshot<V>(List<Item<V>> items, int totalWeight) {}

    private final Random random;
    private volatile SelectorSnapshot<V> snapshot;

    // Конструктор принимает все элементы сразу
    public WeightedRandomSelector(List<Item<V>> items, Random random) {
        this.random = random;
        List<Item<V>> copy = items != null ? new ArrayList<>(items) : new ArrayList<>();
        var totalWeight = copy.stream().mapToInt(Item::weight).sum();
        this.snapshot = new SelectorSnapshot<>(List.copyOf(copy), totalWeight);
    }

    // Возвращает случайное значение с учетом весов
    public V getRandomElement() {
        SelectorSnapshot<V> currentSnapshot = this.snapshot;
        var totalWeight = currentSnapshot.totalWeight();

        if (totalWeight <= 0) {
            throw new IllegalStateException("Селектор пуст или веса некорректны");
        }

        int target = random.nextInt(totalWeight);
        int currentWeight = 0;

        for (Item<V> item : currentSnapshot.items()) {
            currentWeight += item.weight();
            if (target < currentWeight) {
                return item.value();
            }
        }

        throw new IllegalStateException("Непредвиденная ошибка выборки");
    }

    public synchronized void add(V value, int weight) {
        if (weight < 1) return;
        var newItems = new ArrayList<>(snapshot.items);
        newItems.add(new Item<>(value, weight));
        var totalWeight = snapshot.totalWeight() + weight;
        this.snapshot = new SelectorSnapshot<>(List.copyOf(newItems), totalWeight);
    }

    public List<Item<V>> getItems() {
        return snapshot.items();
    }
}

