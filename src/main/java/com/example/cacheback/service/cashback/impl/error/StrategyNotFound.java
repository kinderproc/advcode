package com.example.cacheback.service.cashback.impl.error;

public class StrategyNotFound extends RuntimeException {

    public StrategyNotFound(String msg) {
        super(msg);
    }
}
