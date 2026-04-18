package com.example.cacheback.service.cashback.impl;

import com.example.cacheback.model.ApplyCashBackResponse;
import com.example.cacheback.model.CashBackType;
import com.example.cacheback.model.Transaction;
import com.example.cacheback.repository.CashBackRepo;
import com.example.cacheback.service.cashback.impl.error.CashbackTypeNotFound;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CashbackService {

    private static final long CAP = 5000;
    private final UserCashbackService userCashbackService;
    private final CashBackRepo repo;

    public CashbackService(UserCashbackService userCashbackService, CashBackRepo repo) {
        this.userCashbackService = userCashbackService;
        this.repo = repo;
    }

    public ApplyCashBackResponse applyCashback(UUID clientId, List<Transaction> transactions) {
        var typeStr = repo.getCashTypeByClientId(clientId.toString());

        if (typeStr == null) {
            System.out.println("Can't find cashback type for client " + typeStr);
            throw new CashbackTypeNotFound("Can't find cashback type for client " + clientId);
        }

        CashBackType type;
        try {
            type = CashBackType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            System.out.println("User has unknown cash type " + typeStr + ". Using default one.");
            type = CashBackType.FIXED;
        }

        final var finalType = type;
        List<Transaction> calculated = transactions.stream()
            .map(trx -> userCashbackService.calcCashBack(trx, finalType))
            .toList();

        var totalCashback = calculated.stream()
                .map(Transaction::cashBack)
                .reduce(0L, Long::sum);
        List<Transaction> normalized = null;

        if (CashBackType.FIXED.equals(type) && totalCashback > CAP) {
            normalized = normalizeFixedCashback(calculated, totalCashback);

            totalCashback = normalized.stream()
                    .map(Transaction::cashBack)
                    .reduce(0L, Long::sum);
        }

        return new ApplyCashBackResponse(normalized != null ? normalized : calculated, totalCashback);
    }

    private List<Transaction> normalizeFixedCashback(List<Transaction> transactions, long totalCashback) {
        if (totalCashback == 0) return new ArrayList<>(transactions);

        long distributed = 0;
        List<Transaction> normalized = new ArrayList<>();

        for (int i = 0; i < transactions.size(); i++) {
            var trx = transactions.get(i);
            long cashBack;

            if (i == transactions.size() - 1) {
                cashBack = CAP - distributed;
                normalized.add(new Transaction(trx.id(), trx.category(), trx.amount(), cashBack));
                break;
            }

            cashBack = CAP * trx.cashBack() / totalCashback;
            normalized.add(new Transaction(trx.id(), trx.category(), trx.amount(), cashBack));
            distributed += cashBack;
        }

        return normalized;
    }
}
