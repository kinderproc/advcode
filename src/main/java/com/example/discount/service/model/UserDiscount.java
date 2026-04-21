package com.example.discount.service.model;

import java.util.UUID;

public record UserDiscount(
    DiscountType type,
    long discount
) {
}
