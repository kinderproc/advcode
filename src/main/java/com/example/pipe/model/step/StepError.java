package com.example.pipe.model.step;

public record StepError(
        String stepName,
        Object input,
        Exception exception,
        int attemptNumber
) {}
