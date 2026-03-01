package com.example.delivery.calculation.step;

import com.example.delivery.DistributionException;
import com.example.delivery.LoyaltyRepo;
import com.example.delivery.calculation.CalculationState;
import com.example.delivery.calculation.util.CalculationUtils;

public class RestaurantStep implements CalculationStep {
    private static final int PERCENT = 10;
    private final LoyaltyRepo loyaltyRepo;

    public RestaurantStep(LoyaltyRepo loyaltyRepo) {
        this.loyaltyRepo = loyaltyRepo;
    }

    @Override
    public void apply(CalculationState state) throws DistributionException {
        var isLoyalty = loyaltyRepo.isLoyalty(state.getDelivery().restaurantId());

        if (isLoyalty) {
            var amount = CalculationUtils.floorPercent(state.getTipAmount(), PERCENT);
            if (amount < 0) throw new DistributionException("DS-005", "Restaurant amount is negative");
            state.setRestaurantAmount(amount);
        }
    }
}
