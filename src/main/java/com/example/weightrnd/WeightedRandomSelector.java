package com.example.weightrnd;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WeightedRandomSelector {

    // Внутренний класс для хранения элемента
    public static class Item {
        public int value; // Сейчас умеет хранить только целые числа
        public int weight;

        public Item(int value, int weight) {
            this.value = value;
            this.weight = weight;
        }
    }

    private final List<Item> items;
    private final Random random = new Random();

    // Конструктор принимает все элементы сразу
    public WeightedRandomSelector(List<Item> items) {
        this.items = new ArrayList<>(items);
    }

    // Возвращает случайное значение с учетом весов
    public int getRandomElement() {
        int totalWeight = 0;
        for (Item item : items) {
            totalWeight += item.weight;
        }

        int target = random.nextInt(totalWeight);
        int currentWeight = 0;

        for (Item item : items) {
            currentWeight += item.weight;
            if (target < currentWeight) {
                return item.value;
            }
        }

        throw new IllegalStateException("Селектор пуст или веса некорректны");
    }
}

