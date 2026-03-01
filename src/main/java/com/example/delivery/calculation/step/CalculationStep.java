package com.example.delivery.calculation.step;

import com.example.delivery.DistributionException;
import com.example.delivery.calculation.CalculationState;

public interface CalculationStep {

    void apply(CalculationState state) throws DistributionException;
}
