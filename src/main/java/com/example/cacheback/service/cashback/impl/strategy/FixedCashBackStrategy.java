package com.example.cacheback.service.cashback.impl.strategy;

import com.example.cacheback.model.CashBackType;
import com.example.cacheback.model.Transaction;
import com.example.cacheback.repository.CashBackRepo;

public class FixedCashBackStrategy implements CashBackStrategy {

    private static final int PERCENT = 2;

    @Override
    public long calcCashBack(Transaction trx) {
        return Math.round(trx.amount() * PERCENT / 100.0);
    }

    @Override
    public CashBackType getSupportedType() {
        return CashBackType.FIXED;
    }
}
