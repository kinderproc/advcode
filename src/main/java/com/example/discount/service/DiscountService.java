package com.example.discount.service;

import com.example.discount.service.exception.DiscountNotFoundException;
import com.example.discount.service.exception.StrategyNotDefinedException;
import com.example.discount.service.model.ApplyDiscountResponse;
import com.example.discount.service.model.Position;
import com.example.discount.service.model.DiscountType;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DiscountService {

    private final UserDiscountService userDiscountService;
    private final Map<DiscountType, DiscountStrategy> strategies;

    public DiscountService(Map<DiscountType, DiscountStrategy> strategies, UserDiscountService userDiscountService) {
        this.userDiscountService = userDiscountService;
        this.strategies = strategies;
    }

    public ApplyDiscountResponse applyDiscount(UUID userId, List<Position> cart) {
        var userDiscount = userDiscountService.getDiscount(userId);
        if (userDiscount == null) {
            throw new DiscountNotFoundException("Not found discount for user %s".formatted(userId));
        }

        var strategy = strategies.get(userDiscount.type());
        if (strategy == null) {
            throw new StrategyNotDefinedException("Strategy is not defined for type %s".formatted(userDiscount.type()));
        }

        List<Position> discounted = strategy.applyDiscount(cart, userDiscount.discount());
        var discountedTotal = discounted.stream()
            .map(Position::finalPrice)
            .reduce(0L, Long::sum);

        return new ApplyDiscountResponse(discounted, discountedTotal);
    }
}
