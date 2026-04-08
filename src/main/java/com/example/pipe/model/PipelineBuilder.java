package com.example.pipe.model;

import com.example.pipe.exception.BuildException;
import com.example.pipe.model.stage.SingleStepStage;
import com.example.pipe.model.stage.StageNode;
import com.example.pipe.model.step.PipelineStep;

import java.util.ArrayList;
import java.util.List;

/**
 * Построитель конвейера (fluent API).
 */
public interface PipelineBuilder<I> {

    /** Добавить шаг обработки */
    <O> PipelineBuilder<O> then(PipelineStep<I, O> step);

    /** Построить конвейер */
    Pipeline<I> build();

    public static class DefaultPipelineBuilder<I> implements PipelineBuilder<I> {

        private final List<StageNode<?, ?>> stages;

        public DefaultPipelineBuilder(List<StageNode<?, ?>> stages) {
            this.stages = stages;
        }

        @Override
        public <O> PipelineBuilder<O> then(PipelineStep<I, O> step) {
            var stageNode = new StageNode<I, O>(step.name(), new SingleStepStage<>(step));
            var newStages = new ArrayList<>(stages);
            newStages.add(stageNode);
            return new DefaultPipelineBuilder<>(newStages);
        }

        @Override
        public Pipeline<I> build() {
            if (stages == null || stages.isEmpty()) throw new BuildException("Pipeline has not stages");
            return new Pipeline.DefaultPipeline(stages);
        }
    }
}
