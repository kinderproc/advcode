package com.example.pipe.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PipelineContext {
    // Shared state между шагами
    private final Map<String, Object> attributes = new ConcurrentHashMap<>();

    public void set(String key, Object value) { attributes.put(key, value); }
    public <T> T get(String key, Class<T> type) { return type.cast(attributes.get(key)); }
}
