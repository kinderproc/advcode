package com.example.cacheback.service.cashback.impl;

import com.example.cacheback.model.CashBackType;
import com.example.cacheback.model.Transaction;
import com.example.cacheback.service.cashback.impl.error.StrategyNotFound;

public class UserCacheBackServiceImpl implements UserCashbackService {

    @Override
    public Transaction calcCashBack(Transaction trx, CashBackType type) {
        var strategy = allStrategies().stream()
                .filter(s -> s.supported(type))
                .findFirst()
                .orElseThrow(() -> new StrategyNotFound("There is no strategy for type " + type));

        var cashBack = strategy.calcCashBack(trx);
        return new Transaction(trx.id(), trx.category(), trx.amount(), cashBack);
    }
}
