package com.example;

public interface RateLimiter {
    /**
        @param userId - идентификатор пользователя
        @param maxRequests - максимальное количество запросов в окно
        @param windowSizeMillis - размер временного окна в миллисекундах
        @return true, если запрос разрешен, false — если лимит превышен
    */
    boolean isAllowed(String userId, int maxRequests, long windowSizeMillis);
}
