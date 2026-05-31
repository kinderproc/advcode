package com.example;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Банкомат.
 * Инициализируется набором купюр и умеет выдавать купюры для заданной суммы, либо отвечать отказом.
 * При выдаче купюры списываются с баланса банкомата.
 * Допустимые номиналы:
 * - 50₽, 100₽, 500₽, 1000₽, 5000₽.
 * - 20 EUR, 100 EUR, 500 EUR
 *
 * Каждая валюта обрабатывается отдельно, обмен валют банкоматом не поддерживается.
 *
 * Банкомат может использоваться многопоточно (например, резервирование выдачи денег из приложения).
 * Поддержку многопоточности можно вынести в отдельную итерацию.
 */
public class Atm {
    private static final int[] NOMINALS_RUB = new int[] {50, 100, 500, 1000, 5000};
    private static final int[] NOMINALS_EUR = new int[] {20, 100, 500};
    private final Map<Integer, Integer> cashRub;
    private final Map<Integer, Integer> cashEur;

    public Atm(Map<Integer, Integer> cashRub, Map<Integer, Integer> cashEur) {
        this.cashRub = new HashMap<>(cashRub);
        this.cashEur = new HashMap<>(cashEur);
    }

    public synchronized Map<Integer, Integer> getAmount(int amount, Currency currency) {
        if (amount < 1) throw new IllegalArgumentException("Wrong amount");
        int[] nominals = currency == Currency.RUB ? NOMINALS_RUB : NOMINALS_EUR;
        Map<Integer, Integer> cash = currency == Currency.RUB ? cashRub : cashEur;
        Map<Integer, Integer> res = getAmountMap(amount, nominals, cash);

        res.forEach((nom, cnt) -> cash.put(nom, cash.getOrDefault(nom, 0) - cnt));

        return res;
    }

    public synchronized int getNominalCount(Integer nominal, Currency currency) {
        Map<Integer, Integer> cash = currency == Currency.RUB ? cashRub : cashEur;
        return cash.getOrDefault(nominal, 0);
    }

    private Map<Integer, Integer> getAmountMap(int amount, int[] nominals, Map<Integer, Integer> cash) {
        Map<Integer, Integer> amountMap = new HashMap<>();
        int remaining = amount;

        for (int i = nominals.length - 1; i >= 0; i--) {
            int nominal = nominals[i];
            int banknotes = Math.min(cash.getOrDefault(nominal, 0), remaining/nominal);

            if (banknotes > 0) {
                amountMap.put(nominal, banknotes);
            }

            remaining -= banknotes * nominal;
            if (remaining == 0) break;
        }

        if (remaining != 0) {
            return Collections.emptyMap();
        }

        return amountMap;
    }

    public enum Currency {
        EUR, RUB
    }
}
