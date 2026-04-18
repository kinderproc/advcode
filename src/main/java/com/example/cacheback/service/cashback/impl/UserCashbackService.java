package com.example.cacheback.service.cashback.impl;

import com.example.cacheback.model.CashBackType;
import com.example.cacheback.model.Transaction;
import com.example.cacheback.service.cashback.impl.strategy.CashBackStrategy;
import com.example.cacheback.service.cashback.impl.strategy.CategoryCashBackStrategy;
import com.example.cacheback.service.cashback.impl.strategy.FixedCashBackStrategy;

import java.util.List;

public interface UserCashbackService {

    Transaction calcCashBack(Transaction trx, CashBackType type);

    default List<CashBackStrategy> allStrategies() {
        return List.of(
            new FixedCashBackStrategy(),
            new CategoryCashBackStrategy()
        );
    }
}
