package com.example.delivery.calculation.step;

import com.example.delivery.DistributionException;
import com.example.delivery.calculation.CalculationState;

public class CourierStep implements CalculationStep {
    @Override
    public void apply(CalculationState state) throws DistributionException {
        var amount = state.getTipAmount() - state.getPlatformAmount() - state.getRestaurantAmount();
        if (amount < 0) throw new DistributionException("DS-006", "Courier amount is negative");
        state.setCourierAmount(amount);
    }
}
