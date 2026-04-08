package com.example.pipe.model;

import com.example.pipe.model.stage.Stage;
import com.example.pipe.model.stage.StageNode;
import com.example.pipe.model.step.StepResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface Pipeline<I> {
    PipelineResult execute(I input);
    PipelineResult executeBatch(List<I> inputs);

    public static class DefaultPipeline<I> implements Pipeline<I> {

        private final List<StageNode<?, ?>> stages;

        public DefaultPipeline(List<StageNode<?, ?>> stages) {
            this.stages = new ArrayList<>(stages);
        }

        @Override
        public PipelineResult execute(I input) {
            // Object current = input;
            // PipelineContext ctx = new PipelineContext();
            // for (StageNode<?, ?> node : stages) {
            //     StepResult<?> r = ((Stage<Object, ?>)node.stage()).apply(current, ctx);
            //     switch (r) {
            //         case StepResult.Success<?> s -> current = s.value();
            //         case StepResult.Skip<?> s -> return new PipelineResult(false, null, 0, 1, 0, List.of(), null, Map.of());
            //     }
            // }
            return null;
        }

        @Override
        public PipelineResult executeBatch(List<I> inputs) {
            return null;
        }
    }
}
