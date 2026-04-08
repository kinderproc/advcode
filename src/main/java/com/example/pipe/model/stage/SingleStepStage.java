package com.example.pipe.model.stage;

import com.example.pipe.model.PipelineContext;
import com.example.pipe.model.step.PipelineStep;
import com.example.pipe.model.step.StepResult;

public class SingleStepStage<I, O> implements Stage<I, O> {
    private final PipelineStep<I, O> step;

    public SingleStepStage(PipelineStep<I, O> step) {
        this.step = step;
    }

    @Override
    public StepResult<O> apply(I input, PipelineContext ctx) {
        return step.process(input, ctx);
    }
}
