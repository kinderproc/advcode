package com.example;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Вам необходимо реализовать компонент, который ограничивает частоту запросов к API.
 * Ограничение должно работать по алгоритму Фиксированного окна
 * Алгоритм делит время на равные отрезки (например, секунды или минуты). Для каждого пользователя ведется подсчет запросов внутри текущего окна. Если лимит превышен — запрос отклоняется. При наступлении нового окна счетчик сбрасывается.
 * Интерфейс:
 * Реализуйте класс RateLimiter с методом isAllowed:
 */
public class RateLimiterImpl implements RateLimiter {

    private final ConcurrentMap<String, RateEntry> userEntryMap = new ConcurrentHashMap<>();

    @Override
    public boolean isAllowed(String userId, int maxRequests, long windowSizeMillis) {
        validateArguments(userId, maxRequests, windowSizeMillis);
        long windowId = System.currentTimeMillis() / windowSizeMillis;
        // AtomicBoolean используется как обертка, чтоби использовать в лямбде
        AtomicBoolean allowed = new AtomicBoolean(false);

        userEntryMap.compute(userId, (key, old) -> {
            if (old == null || windowId != old.windowId()) {
                allowed.set(true);
                return new RateEntry(1, windowId);
            }

            if (old.count() < maxRequests) {
                allowed.set(true);
                return new RateEntry(old.count() + 1, windowId);
            }

            return old;
        });

        return allowed.get();
    }

    private void validateArguments(String userId, int maxRequests, long windowSizeMillis) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User id is null or blank");
        }
        if (maxRequests < 1) {
            throw new IllegalArgumentException("Max requests is negative");
        }
        if (windowSizeMillis < 1) {
            throw new IllegalArgumentException("Window size is negative");
        }
    }

    private record RateEntry(int count, long windowId) {}
}
