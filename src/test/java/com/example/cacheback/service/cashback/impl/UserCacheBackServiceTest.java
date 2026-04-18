package com.example.cacheback.service.cashback.impl;

import com.example.cacheback.model.CashBackType;
import com.example.cacheback.model.Category;
import com.example.cacheback.model.Transaction;
import com.example.cacheback.service.cashback.impl.error.StrategyNotFound;
import com.example.cacheback.service.cashback.impl.strategy.CashBackStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserCacheBackServiceTest {

    @InjectMocks
    @Spy
    UserCacheBackServiceImpl sut;

    @Test
    void calcCashBack_whenStrategyNotFound_thenError() {
        Transaction trx = new Transaction(UUID.randomUUID(), Category.FOOD, 1234, 0);
        CashBackType type = CashBackType.CATEGORY;
        when(sut.allStrategies()).thenReturn(List.of(new UnknownStrategy()));
        assertThrows(StrategyNotFound.class, () -> sut.calcCashBack(trx, type));
    }

    @Test
    void calcCashBack_categoryHappyPath() {
        Transaction trx = new Transaction(UUID.randomUUID(), Category.FOOD, 1234, 0);
        CashBackType type = CashBackType.CATEGORY;
        long calculatedCashback = 62;
        var actual = sut.calcCashBack(trx, type);
        assertEquals(trx.id(), actual.id());
        assertEquals(trx.category(), actual.category());
        assertEquals(trx.amount(), actual.amount());
        assertEquals(calculatedCashback, actual.cashBack());
    }

    @Test
    void calcCashBack_fixedHappyPath() {
        Transaction trx = new Transaction(UUID.randomUUID(), Category.FOOD, 1234, 0);
        CashBackType type = CashBackType.FIXED;
        long calculatedCashback = 25;
        var actual = sut.calcCashBack(trx, type);
        assertEquals(trx.id(), actual.id());
        assertEquals(trx.category(), actual.category());
        assertEquals(trx.amount(), actual.amount());
        assertEquals(calculatedCashback, actual.cashBack());
    }

    private class UnknownStrategy implements CashBackStrategy {

        @Override
        public boolean supported(CashBackType type) {
            return false;
        }

        @Override
        public long calcCashBack(Transaction trx) {
            return 0;
        }
    }
}