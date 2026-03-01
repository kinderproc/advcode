package com.example.delivery.calculation.step;

import com.example.delivery.DistributionException;
import com.example.delivery.calculation.CalculationState;

public class PostvalidationStep implements CalculationStep {
    @Override
    public void apply(CalculationState state) throws DistributionException {
        var tips = state.getTipAmount();
        var platform = state.getPlatformAmount();
        var restaurant = state.getRestaurantAmount();
        var courier = state.getCourierAmount();

        if (courier + platform + restaurant != tips)
            throw new DistributionException("DS-003", "Sum participants amounts is not equal to tip amount");
    }
}
