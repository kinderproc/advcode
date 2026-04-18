package com.example.cacheback.model;

import java.util.UUID;

public record Transaction (
    UUID id,
    Category category,
    long amount,
    long cashBack) {

    public Transaction withCashBack(long cashBack) {
        return new Transaction(id, category, amount, cashBack);
    }
}
