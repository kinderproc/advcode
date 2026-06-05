package com.example;

import java.util.List;

// Интерфейс базы данных
public interface DatabaseClient {

    void flush(List<String> batch);
}
