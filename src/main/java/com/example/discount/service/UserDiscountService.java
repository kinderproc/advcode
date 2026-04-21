package com.example.discount.service;

import com.example.discount.service.model.UserDiscount;

import java.util.UUID;

public interface UserDiscountService {
    UserDiscount getDiscount(UUID userId);
}
