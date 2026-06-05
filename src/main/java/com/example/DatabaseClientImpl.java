package com.example;

import java.util.List;

public class DatabaseClientImpl implements DatabaseClient {
    @Override
    public void flush(List<String> batch) {
        System.out.println("Данные загружены в БД");
    }
}
