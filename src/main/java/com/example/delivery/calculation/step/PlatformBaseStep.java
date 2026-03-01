package com.example.delivery.calculation.step;

import com.example.delivery.DistributionException;
import com.example.delivery.calculation.CalculationState;
import com.example.delivery.calculation.util.CalculationUtils;

public class PlatformBaseStep implements CalculationStep {

    private static final int PERCENT = 5;

    @Override
    public void apply(CalculationState state) throws DistributionException {
        var amount = CalculationUtils.floorPercent(state.getTipAmount(), PERCENT);
        if (amount < 0) throw new DistributionException("DS-004", "Platform amount is negative");
        state.setPlatformAmount(amount);
    }
}
