package com.example.pipe.model.stage;

public record StageNode<I, O> (String name, Stage<I, O> stage) {
}
