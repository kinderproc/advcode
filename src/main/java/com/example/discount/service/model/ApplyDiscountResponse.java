package com.example.discount.service.model;

import java.util.List;

public record ApplyDiscountResponse(
    List<Position> discounted,
    long totalWithDiscount
) {
}
