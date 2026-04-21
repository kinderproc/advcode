package com.example.discount.service.impl;

import com.example.discount.service.DiscountStrategy;
import com.example.discount.service.model.Position;
import com.example.discount.service.model.DiscountType;

import java.util.ArrayList;
import java.util.List;

public class PercentDiscount implements DiscountStrategy {

    @Override
    public DiscountType type() {
        return DiscountType.PERCENT;
    }

    @Override
    public List<Position> applyDiscount(List<Position> cart, long discount) {
        var total = calcTotal(cart);

        if (total == 0) {
            return cart.stream()
                    .map(p -> new Position(p.id(), p.price(), p.price()))
                    .toList();
        }

        var totalDiscount = Math.round(total * discount / 100.0);
        var distributed = 0L;
        var discounted = new ArrayList<Position>();

        for (int i = 0; i < cart.size(); i++) {
            var card = cart.get(i);
            long positionDiscount;
            if (i == cart.size() - 1) {
                positionDiscount = totalDiscount - distributed;
            } else {
                positionDiscount = Math.round((double) totalDiscount * card.price() / total);
                distributed += positionDiscount;
            }
            var finalPrice = card.price() - positionDiscount;
            discounted.add(new Position(card.id(), card.price(), finalPrice));
        }

        return discounted;
    }
}
