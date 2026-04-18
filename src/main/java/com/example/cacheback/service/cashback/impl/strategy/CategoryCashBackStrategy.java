package com.example.cacheback.service.cashback.impl.strategy;

import com.example.cacheback.model.CashBackType;
import com.example.cacheback.model.Transaction;
import com.example.cacheback.repository.CashBackRepo;

public class CategoryCashBackStrategy implements CashBackStrategy {

    private final CashBackRepo repo = new CashBackRepo();

    @Override
    public long calcCashBack(Transaction trx) {
        if (trx.category() == null) {
            throw new RuntimeException("Category is not defined for transaction " + trx.id());
        }

        var percent = repo.getCashPercentByCategory(trx.category());
        return Math.round(trx.amount() * percent / 100.0);
    }

    @Override
    public CashBackType getSupportedType() {
        return CashBackType.CATEGORY;
    }
}
