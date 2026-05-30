package com.example.weightrnd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class WeightedRandomSelectorTest {

    @Test
    void testSingleElementAlwaysReturned() {
        WeightedRandomSelector.Item<Integer> item = new WeightedRandomSelector.Item<>(42, 10);
        WeightedRandomSelector<Integer> selector = new WeightedRandomSelector<>(List.of(item));

        // Первый простой тест: если элемент один, он всегда должен выбираться
        for (int i = 0; i < 100; i++) {
            assertEquals(42, selector.getRandomElement());
        }
    }

    @Test
    void testDistributionIsRoughlyCorrect() {
        WeightedRandomSelector.Item<Integer> item1 = new WeightedRandomSelector.Item<>(1, 10);
        WeightedRandomSelector.Item<Integer> item2 = new WeightedRandomSelector.Item<>(2, 20);
        WeightedRandomSelector<Integer> selector = new WeightedRandomSelector<>(List.of(item1, item2));

        // Второй простой тест: проверяет приблизительное распределение вероятностей
        int count1 = 0;
        int count2 = 0;
        int iterations = 3000;

        for (int i = 0; i < iterations; i++) {
            int result = selector.getRandomElement();
            if (result == 1) count1++;
            if (result == 2) count2++;
        }

        // Элемент '2' имеет в два раза больше вес, чем '1'
        assertTrue(count2 > count1, "Элемент с большим весом должен выпадать чаще");
    }

    @Test
    void testDistributionIsRoughlyCorrectWithStrings() {
        WeightedRandomSelector.Item<String> item1 = new WeightedRandomSelector.Item<>("Hello", 10);
        WeightedRandomSelector.Item<String> item2 = new WeightedRandomSelector.Item<>("World", 20);
        WeightedRandomSelector<String> selector = new WeightedRandomSelector<>(List.of(item1, item2));

        // Второй простой тест: проверяет приблизительное распределение вероятностей
        int count1 = 0;
        int count2 = 0;
        int iterations = 3000;

        for (int i = 0; i < iterations; i++) {
            String result = selector.getRandomElement();
            if ("Hello".equals(result)) count1++;
            if ("World".equals(result)) count2++;
        }

        // Элемент '2' имеет в два раза больше вес, чем '1'
        assertTrue(count2 > count1, "Элемент с большим весом должен выпадать чаще");
    }
}
