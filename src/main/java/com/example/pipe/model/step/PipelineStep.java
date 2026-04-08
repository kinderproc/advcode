package com.example.pipe.model.step;

import com.example.pipe.model.PipelineContext;

public interface PipelineStep<I, O> {

    String name();

    StepResult<O> process(I input, PipelineContext context);
}
