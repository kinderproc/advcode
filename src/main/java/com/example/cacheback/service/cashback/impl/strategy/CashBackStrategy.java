package com.example.cacheback.service.cashback.impl.strategy;

import com.example.cacheback.model.CashBackType;
import com.example.cacheback.model.Transaction;

import static com.example.cacheback.model.CashBackType.UNSUPPORTED;

public interface CashBackStrategy {

    default boolean supported(CashBackType type) {
      return getSupportedType().equals(type);
    }

    long calcCashBack(Transaction trx);

    default CashBackType getSupportedType() {
        return UNSUPPORTED;
    }
}
