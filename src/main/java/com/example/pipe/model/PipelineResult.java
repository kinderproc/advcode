package com.example.pipe.model;

import com.example.pipe.model.step.StepError;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public record PipelineResult(
        boolean success,
        Object output,
        int processed,
        int skipped,
        int failed,
        List<StepError> errors,
        Duration totalDuration,
        Map<String, Duration> stepDurations  // профилирование каждого шага
) {}