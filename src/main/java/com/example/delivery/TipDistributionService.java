package com.example.delivery;

import com.example.delivery.calculation.CalculationState;
import com.example.delivery.calculation.step.CalculationStep;
import com.example.delivery.calculation.step.CourierStep;
import com.example.delivery.calculation.step.HardBonusAdjustmentStep;
import com.example.delivery.calculation.step.PlatformBaseStep;
import com.example.delivery.calculation.step.PostvalidationStep;
import com.example.delivery.calculation.step.PrevalidationStep;
import com.example.delivery.calculation.step.RestaurantStep;
import com.example.delivery.model.Delivery;
import com.example.delivery.model.DistributionResult;

import java.util.List;

/**
 * Сервис распределения чаевых.
 *
 * Правила округления: в копейках, округление вниз для платформы и ресторана,
 * остаток — курьеру (сумма долей должна равняться исходным чаевым).
 */
class TipDistributionService {
    private final List<CalculationStep> steps;

    public TipDistributionService(LoyaltyRepo loyaltyRepo) {
        steps = List.of(
            new PrevalidationStep(),
            new PlatformBaseStep(),
            new RestaurantStep(loyaltyRepo),
            new HardBonusAdjustmentStep(),
            new CourierStep(),
            new PostvalidationStep());
    }

    /**
     * Распределить чаевые между участниками.
     *
     * @param tipAmount сумма чаевых в копейках
     * @param delivery информация о доставке
     * @return результат распределения
     */
    public DistributionResult distribute(long tipAmount, Delivery delivery) {
        var state = new CalculationState();
        state.setTipAmount(tipAmount);
        state.setDelivery(delivery);

        for (CalculationStep step : steps) step.apply(state);

        return new DistributionResult(state.getPlatformAmount(), state.getRestaurantAmount(), state.getCourierAmount());
    }
}
