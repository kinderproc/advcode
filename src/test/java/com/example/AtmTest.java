package com.example;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AtmTest {

    @Test
    void test1() {
        Map<Integer, Integer> cashRub = new HashMap<>();
        cashRub.put(50, 10);
        cashRub.put(100, 5);
        cashRub.put(500, 3);
        cashRub.put(1000, 1);

        Map<Integer, Integer> cashEur = new HashMap<>();
        cashEur.put(20, 20);
        cashEur.put(100, 10);
        cashEur.put(500, 5);

        Atm atm = new Atm(cashRub, cashEur);

        Map<Integer, Integer> amountMap = atm.getAmount(2200, Atm.Currency.RUB);
        assertEquals(3, amountMap.size());
        assertEquals(1, amountMap.get(1000));
        assertEquals(2, amountMap.get(500));
        assertEquals(2, amountMap.get(100));
        assertEquals(0, atm.getNominalCount(1000, Atm.Currency.RUB));
        assertEquals(1, atm.getNominalCount(500, Atm.Currency.RUB));
        assertEquals(3, atm.getNominalCount(100, Atm.Currency.RUB));
        assertEquals(10, atm.getNominalCount(50, Atm.Currency.RUB));


        amountMap = atm.getAmount(780, Atm.Currency.EUR);
        assertEquals(3, amountMap.size());
        assertEquals(4, amountMap.get(20));
        assertEquals(2, amountMap.get(100));
        assertEquals(1, amountMap.get(500));
    }
}