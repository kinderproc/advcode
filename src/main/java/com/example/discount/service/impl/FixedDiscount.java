package com.example.discount.service.impl;

import com.example.discount.service.DiscountStrategy;
import com.example.discount.service.model.Position;
import com.example.discount.service.model.DiscountType;

import java.util.ArrayList;
import java.util.List;

public class FixedDiscount implements DiscountStrategy {

    @Override
    public DiscountType type() {
        return DiscountType.FIXED;
    }

    @Override
    public List<Position> applyDiscount(List<Position> cart, long originDiscount) {
        var discounted = new ArrayList<Position>();
        var distributed = 0L;
        var total = calcTotal(cart);

        if (total == 0) {
            return cart.stream()
                .map(p -> new Position(p.id(), p.price(), p.price()))
                .toList();
        }

        var discount = Math.min(originDiscount, total);

        for (int i = 0; i < cart.size(); i++) {
            var position = cart.get(i);
            long positionDiscount;
            if (i == cart.size() - 1) {
                positionDiscount = discount - distributed;
            } else {
                positionDiscount = Math.round((double) discount * position.price() / total);
                distributed += positionDiscount;
            }
            long finalPrice = position.price() - positionDiscount;
            discounted.add(new Position(position.id(), position.price(), finalPrice));
        }

        return discounted;
    }
}
