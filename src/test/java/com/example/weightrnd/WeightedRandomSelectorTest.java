package com.example.weightrnd;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Random;

@ExtendWith(MockitoExtension.class)
class WeightedRandomSelectorTest {

    @Test
    void testSingleElementAlwaysReturned() {
        WeightedRandomSelector.Item<Integer> item = new WeightedRandomSelector.Item<>(42, 10);
        WeightedRandomSelector<Integer> selector = new WeightedRandomSelector<>(List.of(item), new Random());

        // Первый простой тест: если элемент один, он всегда должен выбираться
        for (int i = 0; i < 100; i++) {
            assertEquals(42, selector.getRandomElement());
        }
    }

    @Test
    void testDistributionIsRoughlyCorrect() {
        Random random = Mockito.mock(Random.class);
        WeightedRandomSelector.Item<Integer> item1 = new WeightedRandomSelector.Item<>(1, 5);
        WeightedRandomSelector.Item<Integer> item2 = new WeightedRandomSelector.Item<>(2, 15);
        WeightedRandomSelector<Integer> selector = new WeightedRandomSelector<>(List.of(item1, item2), random);
        when(random.nextInt(anyInt()))
            .thenReturn(5)
            .thenReturn(5)
            .thenReturn(15)
            .thenReturn(15)
            .thenReturn(15);

        // Второй простой тест: проверяет приблизительное распределение вероятностей
        int count1 = 0;
        int count2 = 0;
        int iterations = 5;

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
        Random random = Mockito.mock(Random.class);
        WeightedRandomSelector.Item<String> item1 = new WeightedRandomSelector.Item<>("Hello", 5);
        WeightedRandomSelector.Item<String> item2 = new WeightedRandomSelector.Item<>("World", 15);
        WeightedRandomSelector<String> selector = new WeightedRandomSelector<>(List.of(item1, item2), random);
        when(random.nextInt(anyInt()))
            .thenReturn(5)
            .thenReturn(5)
            .thenReturn(15)
            .thenReturn(15)
            .thenReturn(15);

        // Второй простой тест: проверяет приблизительное распределение вероятностей
        int count1 = 0;
        int count2 = 0;
        int iterations = 5;

        for (int i = 0; i < iterations; i++) {
            String result = selector.getRandomElement();
            if ("Hello".equals(result)) count1++;
            if ("World".equals(result)) count2++;
        }

        // Элемент '2' имеет в два раза больше вес, чем '1'
        assertTrue(count2 > count1, "Элемент с большим весом должен выпадать чаще");
    }

    @Test
    void testWeightedRandomAdd() {
        Random random = Mockito.mock(Random.class);
        WeightedRandomSelector.Item<Integer> item1 = new WeightedRandomSelector.Item<>(1, 5);
        WeightedRandomSelector.Item<Integer> item2 = new WeightedRandomSelector.Item<>(2, 15);
        WeightedRandomSelector<Integer> selector = new WeightedRandomSelector<>(List.of(item1, item2), random);
        selector.add(3, 40);
        var actual = selector.getItems();
        assertEquals(3, actual.size());
        selector.add(4, 0);
        actual = selector.getItems();
        assertEquals(3, actual.size());
    }
}
