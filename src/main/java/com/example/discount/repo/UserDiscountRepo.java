package com.example.discount.repo;

import com.example.discount.service.model.UserDiscount;

import java.util.Map;
import java.util.UUID;

import static com.example.discount.service.model.DiscountType.FIXED;
import static com.example.discount.service.model.DiscountType.PERCENT;

public class UserDiscountRepo {

    Map<String, UserDiscount> discountByUserId = Map.of(
        "0dd20b9a-b935-4cf4-b1f3-27a45fb70858", new UserDiscount(FIXED, 10),
        "8eb7a1a2-632c-40c3-a1f5-ab02149b7d28", new UserDiscount(PERCENT, 15),
        "0ba6b46d-ca5b-4689-aa6d-584251343e8e", new UserDiscount(FIXED, 17)
    );

    public UserDiscount discountByUserId(UUID userId) {
        return discountByUserId.get(userId.toString());
    }
}
