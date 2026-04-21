package com.example.discount.service;

import com.example.discount.service.model.Position;
import com.example.discount.service.model.DiscountType;

import java.util.List;

public interface DiscountStrategy {

    DiscountType type();

    List<Position> applyDiscount(List<Position> cart, long discount);

    default long calcTotal(List<Position> cart) {
        return cart.stream()
            .map(Position::price)
            .reduce(0L, Long::sum);
    }
}
