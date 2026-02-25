package com.example.delivery;

import java.util.List;

public class LoyaltyRepo {
    private static final List<Long> loyaltyList = List.of(1L, 3L); // as list for simplicity

    public boolean isLoyalty(long restaurantId) {
        return loyaltyList.contains(restaurantId);
    }
}
