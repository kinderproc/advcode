package com.example.pipe.model.step;

public sealed interface StepResult<T> {
    record Success<T>(T value) implements StepResult<T> {}
    record Failure<T>(String stepName, Exception error) implements StepResult<T> {}
    record Skip<T>(String reason) implements StepResult<T> {}
}
