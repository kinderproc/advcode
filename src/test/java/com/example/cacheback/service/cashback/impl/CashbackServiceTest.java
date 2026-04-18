package com.example.cacheback.service.cashback.impl;

import com.example.cacheback.model.CashBackType;
import com.example.cacheback.model.Category;
import com.example.cacheback.model.Transaction;
import com.example.cacheback.repository.CashBackRepo;
import com.example.cacheback.service.cashback.impl.error.CashbackTypeNotFound;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CashbackServiceTest {

    @Mock
    private UserCashbackService userCashbackService;
    @Mock
    private CashBackRepo repo;
    @InjectMocks
    private CashbackService sut;

    @Test
    void applyCashBack_whenTypeNotFound_thenError() {
        UUID clientId = UUID.randomUUID();
        assertThrows(CashbackTypeNotFound.class, () -> sut.applyCashback(clientId, List.of()));
    }

    @Test
    void applyCashBack_whenTypeUnknown_thenUsingFixed() {
        UUID clientId = UUID.randomUUID();
        List<Transaction> transactions = List.of(
                new Transaction(UUID.randomUUID(), Category.ENTERTAINMENT, 123456, 123)
        );
        when(userCashbackService.calcCashBack(any(), eq(CashBackType.FIXED))).thenReturn(transactions.getFirst());
        when(repo.getCashTypeByClientId(eq(clientId.toString()))).thenReturn("DUMMY");
        sut.applyCashback(clientId, transactions);
        verify(userCashbackService).calcCashBack(any(Transaction.class), eq(CashBackType.FIXED));
    }

    @Test
    void applyCashBack_whenTypeIsFixed_thenTotalEqualsSum() {
        UUID clientId = UUID.randomUUID();
        List<Transaction> transactions = List.of(
            new Transaction(UUID.randomUUID(), Category.ENTERTAINMENT, 123456, 123),
            new Transaction(UUID.randomUUID(), Category.ENTERTAINMENT, 123457, 124),
            new Transaction(UUID.randomUUID(), Category.FOOD, 123458, 125),
            new Transaction(UUID.randomUUID(), Category.TRAVEL, 123459, 126),
            new Transaction(UUID.randomUUID(), Category.OTHER, 123460, 127)
        );
        when(repo.getCashTypeByClientId(eq(clientId.toString()))).thenReturn(CashBackType.FIXED.toString());
        when(userCashbackService.calcCashBack(any(), any()))
            .thenReturn(transactions.get(0))
            .thenReturn(transactions.get(1))
            .thenReturn(transactions.get(2))
            .thenReturn(transactions.get(3))
            .thenReturn(transactions.get(4));
        var expected = transactions.stream()
            .map(Transaction::cashBack)
            .reduce(0L, Long::sum);
        var actual = sut.applyCashback(clientId, transactions).total();
        assertEquals(expected, actual);
    }

    @Test
    void applyCashBack_whenTypeFixedAndMoreThenCAP_thenResultNormalized() {
        UUID clientId = UUID.randomUUID();
        final long CAP = 5000;
        List<Transaction> transactions = List.of(
                new Transaction(UUID.randomUUID(), Category.ENTERTAINMENT, 123456, 1230),
                new Transaction(UUID.randomUUID(), Category.ENTERTAINMENT, 123457, 1240),
                new Transaction(UUID.randomUUID(), Category.FOOD, 123458, 1250),
                new Transaction(UUID.randomUUID(), Category.TRAVEL, 123459, 1260),
                new Transaction(UUID.randomUUID(), Category.OTHER, 123460, 1270)
        );
        when(repo.getCashTypeByClientId(eq(clientId.toString()))).thenReturn(CashBackType.FIXED.toString());
        when(userCashbackService.calcCashBack(any(), any()))
                .thenReturn(transactions.get(0))
                .thenReturn(transactions.get(1))
                .thenReturn(transactions.get(2))
                .thenReturn(transactions.get(3))
                .thenReturn(transactions.get(4));
        var actual = sut.applyCashback(clientId, transactions).total();
        assertEquals(CAP, actual);
    }
}