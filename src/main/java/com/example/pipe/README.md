# Задача 9: Конвейер обработки данных (Pipeline)

## Контекст

Вы разрабатываете ETL-систему для обработки пользовательских данных. Данные проходят через цепочку этапов: валидация → обогащение → трансформация → загрузка. Нужен фреймворк для построения таких конвейеров.

## Бизнес-требования

Реализовать фреймворк конвейеров, который:

1. Позволяет строить цепочки обработки из отдельных шагов
2. Поддерживает ветвление (если условие — один путь, иначе — другой)
3. Поддерживает параллельную обработку независимых шагов
4. Обрабатывает ошибки на каждом этапе (retry, skip, fail)

## Задача

```java
/**
 * Один шаг конвейера.
 * Принимает входные данные, возвращает результат или ошибку.
 */
interface PipelineStep<I, O> {

    String name();

    StepResult<O> process(I input, PipelineContext context);
}

/**
 * Построитель конвейера (fluent API).
 */
interface PipelineBuilder<I> {

    /** Добавить шаг обработки */
    <O> PipelineBuilder<O> then(PipelineStep<I, O> step);

    /** Добавить условное ветвление */
    <O> PipelineBuilder<O> branch(
        Predicate<I> condition,
        PipelineStep<I, O> ifTrue,
        PipelineStep<I, O> ifFalse
    );

    /** Выполнить шаги параллельно и объединить результаты */
    <O> PipelineBuilder<O> parallel(
        List<PipelineStep<I, ?>> steps,
        ResultMerger<O> merger
    );

    /** Добавить обработку ошибок для предыдущего шага */
    PipelineBuilder<I> onError(ErrorStrategy strategy);

    /** Построить конвейер */
    Pipeline<I> build();
}

interface Pipeline<I> {
    PipelineResult execute(I input);
    PipelineResult executeBatch(List<I> inputs);
}
```

## Ограничения

- Типобезопасность: вход каждого шага = выход предыдущего (проверяется на этапе компиляции)
- При ошибке: RETRY (до N раз с backoff), SKIP (пропустить элемент), FAIL (остановить весь конвейер)
- Контекст (PipelineContext) доступен всем шагам для обмена метаданными
- Batch-обработка: при `executeBatch` каждый элемент обрабатывается независимо

## Примеры

### Пример 1: Простой конвейер

```java
Pipeline<RawUser> pipeline = Pipeline.<RawUser>builder()
    .then(new ValidateStep())        // RawUser → ValidatedUser
    .then(new EnrichStep())          // ValidatedUser → EnrichedUser
    .then(new TransformStep())       // EnrichedUser → UserDTO
    .then(new LoadStep())            // UserDTO → LoadResult
    .build();

PipelineResult result = pipeline.execute(rawUser);
// result.isSuccess() → true
// result.getOutput() → LoadResult{recordsLoaded=1}
```

### Пример 2: С ветвлением

```java
Pipeline<Order> pipeline = Pipeline.<Order>builder()
    .then(new ValidateOrderStep())
    .branch(
        order -> order.total() > 100_00,
        new PremiumProcessingStep(),   // для крупных заказов
        new StandardProcessingStep()   // для обычных
    )
    .then(new SaveStep())
    .build();
```

### Пример 3: С обработкой ошибок

```java
Pipeline<RawData> pipeline = Pipeline.<RawData>builder()
    .then(new ParseStep())
        .onError(ErrorStrategy.retry(3, Duration.ofSeconds(1)))
    .then(new ValidateStep())
        .onError(ErrorStrategy.skip())  // невалидные записи пропускаем
    .then(new SaveStep())
        .onError(ErrorStrategy.fail())  // ошибка сохранения — останавливаем всё
    .build();

PipelineResult result = pipeline.executeBatch(rawDataList);
// result.getProcessed() → 95
// result.getSkipped() → 3
// result.getFailed() → 2
```

### Пример 4: Параллельные шаги

```java
Pipeline<User> pipeline = Pipeline.<User>builder()
    .then(new ValidateStep())
    .parallel(
        List.of(
            new FetchCreditScore(),   // вызов внешнего API
            new FetchOrderHistory(),  // вызов БД
            new FetchPreferences()    // вызов другого сервиса
        ),
        results -> new UserProfile(   // мёрдж результатов
            results.get(0), results.get(1), results.get(2)
        )
    )
    .then(new BuildResponseStep())
    .build();
```

## Болванки

```java
sealed interface StepResult<T> {
    record Success<T>(T value) implements StepResult<T> {}
    record Failure<T>(String stepName, Exception error) implements StepResult<T> {}
    record Skip<T>(String reason) implements StepResult<T> {}
}

record PipelineResult(
    boolean success,
    Object output,
    int processed,
    int skipped,
    int failed,
    List<StepError> errors,
    Duration totalDuration,
    Map<String, Duration> stepDurations  // профилирование каждого шага
) {}

record StepError(
    String stepName,
    Object input,
    Exception exception,
    int attemptNumber
) {}

class PipelineContext {
    // Shared state между шагами
    private final Map<String, Object> attributes = new ConcurrentHashMap<>();

    public void set(String key, Object value) { attributes.put(key, value); }
    public <T> T get(String key, Class<T> type) { return type.cast(attributes.get(key)); }
}

sealed interface ErrorStrategy {
    record Retry(int maxAttempts, Duration backoff) implements ErrorStrategy {}
    record Skip() implements ErrorStrategy {}
    record Fail() implements ErrorStrategy {}

    static ErrorStrategy retry(int attempts, Duration backoff) {
        return new Retry(attempts, backoff);
    }
    static ErrorStrategy skip() { return new Skip(); }
    static ErrorStrategy fail() { return new Fail(); }
}
```

---

## Фоллоуапы

### Фоллоуап 1: Мониторинг и метрики
Прогресс-бар для batch-обработки. Метрики каждого шага (latency, throughput, error rate). Как собирать без засорения кода?

### Фоллоуап 2: Чекпоинты
При падении на шаге 4 из 5 — продолжить с шага 4, а не с начала. Как сохранять промежуточное состояние?

### Фоллоуап 3: Backpressure
Шаг 2 медленнее шага 1. Очередь между ними растёт. Как ограничить? Bounded queue с блокировкой?

### Фоллоуап 4: Динамическая конфигурация
Конвейер описывается в YAML/JSON и строится в рантайме. Как обеспечить типобезопасность? Plugin-система для шагов?

---

## Критерии оценки

| Критерий                | Что смотрим                                                  |
| ----------------------- | ------------------------------------------------------------ |
| Generics                | Типобезопасная цепочка шагов, compile-time проверки          |
| Паттерны                | Chain of Responsibility, Builder, Strategy                   |
| Обработка ошибок        | Retry с backoff, skip, fail — корректная реализация          |
| Параллелизм             | Правильное использование CompletableFuture / ExecutorService |
| API дизайн              | Fluent, читаемый, сложно использовать неправильно            |
