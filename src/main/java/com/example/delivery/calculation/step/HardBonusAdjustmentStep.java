package com.example.delivery.calculation.step;

import com.example.delivery.DistributionException;
import com.example.delivery.calculation.CalculationState;
import com.example.delivery.calculation.util.CalculationUtils;

public class HardBonusAdjustmentStep implements CalculationStep {
    private static final int PERCENT = 15;

    @Override
    public void apply(CalculationState state) throws DistributionException {
        var delivery = state.getDelivery();

        if (delivery.isHardDelivery()) {
            var bonus = CalculationUtils.floorPercent(state.getTipAmount(), PERCENT);
            var take = Math.min(state.getPlatformAmount(), bonus);
            state.setPlatformAmount(state.getPlatformAmount() - take);
        }
    }
}
