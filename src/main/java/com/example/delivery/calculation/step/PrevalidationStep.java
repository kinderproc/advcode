package com.example.delivery.calculation.step;

import com.example.delivery.DistributionException;
import com.example.delivery.calculation.CalculationState;

public class PrevalidationStep implements CalculationStep {
    @Override
    public void apply(CalculationState state) throws DistributionException {
        if (state.getTipAmount() < 0) throw new DistributionException("DS-001", "Tip amount is negative");
        if (state.getDelivery() == null) throw new DistributionException("DS-002", "Input 'Delivery' object is null");
    }
}
