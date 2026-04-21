package com.example.discount.service.impl;

import com.example.discount.repo.UserDiscountRepo;
import com.example.discount.service.UserDiscountService;
import com.example.discount.service.model.UserDiscount;

import java.util.UUID;

public class UserDiscountServiceImpl implements UserDiscountService {

    private final UserDiscountRepo userDiscountRepo;

    public UserDiscountServiceImpl(UserDiscountRepo userDiscountRepo) {
        this.userDiscountRepo = userDiscountRepo;
    }

    @Override
    public UserDiscount getDiscount(UUID userId) {
        return userDiscountRepo.discountByUserId(userId);
    }
}
