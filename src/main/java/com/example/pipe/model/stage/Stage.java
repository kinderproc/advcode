package com.example.pipe.model.stage;

import com.example.pipe.model.PipelineContext;
import com.example.pipe.model.step.StepResult;

public interface Stage<I, O> {

    StepResult<O> apply(I input, PipelineContext ctx);
}
