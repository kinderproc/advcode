package com.example.weightrnd;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WeightedRandomSelector<V> {

    // Внутренний класс для хранения элемента
    public record Item<T>(T value, int weight) {
    }

    private final List<Item<V>> items;
    private final Random random;

    // Конструктор принимает все элементы сразу
    public WeightedRandomSelector(List<Item<V>> items, Random random) {
        this.items = new ArrayList<>(items);
        this.random = random;
    }

    // Возвращает случайное значение с учетом весов
    public V getRandomElement() {
        var totalWeight = items.stream()
            .map(Item::weight)
            .reduce(0, Integer::sum);

        int target = random.nextInt(totalWeight);
        int currentWeight = 0;

        for (Item<V> item : items) {
            currentWeight += item.weight();
            if (target < currentWeight) {
                return item.value();
            }
        }

        throw new IllegalStateException("Селектор пуст или веса некорректны");
    }

    public void add(V value, int weight) {
        if (weight < 1) return;
        items.add(new Item<>(value, weight));
    }

    public List<Item<V>> getItems() {
        return items;
    }
}

