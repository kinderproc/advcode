package com.example.delivery;

/**
 * Сервис распределения чаевых.
 *
 * Правила округления: в копейках, округление вниз для платформы и ресторана,
 * остаток — курьеру (сумма долей должна равняться исходным чаевым).
 */
class TipDistributionService {
    public static final int PLATFORM_PERCENT = 5;
    public static final int COURIER_BONUS_PERCENT = 15;
    public static final int RESTAURANT_PERCENT = 10;

    private final LoyaltyRepo loyaltyRepo;

    public TipDistributionService(LoyaltyRepo loyaltyRepo) {
        this.loyaltyRepo = loyaltyRepo;
    }

    /**
     * Распределить чаевые между участниками.
     *
     * @param tipAmount сумма чаевых в копейках
     * @param delivery информация о доставке
     * @return результат распределения
     */
    public DistributionResult distribute(long tipAmount, Delivery delivery) {
        if (tipAmount < 0) throw new DistributionException("DS-001", "Tip amount is negative");
        if (delivery == null) throw new DistributionException("DS-002", "Input 'Delivery' object is null");

        var bonus = calcCourierBonus(tipAmount, delivery);
        var platform = calcPlatformAmount(tipAmount, bonus);
        var restaurant = calcRestaurantAmount(tipAmount, delivery.restaurantId());
        var courier = calcCourierAmount(tipAmount, platform, restaurant);

        if (courier + platform + restaurant != tipAmount) throw new DistributionException("DS-003", "Sum participants amounts is not equal to tip amount");

        return new DistributionResult(platform, restaurant, courier);
    }

    private long calcCourierAmount(long tipAmount, long platform, long restaurant) {
        if (platform < 0) throw new DistributionException("DS-004", "Platform amount is negative");
        if (restaurant < 0) throw new DistributionException("DS-005", "Restaurant amount is negative");
        var courier = tipAmount - platform - restaurant;
        if (courier < 0) throw new DistributionException("DS-006", "Courier amount is negative");
        return courier;
    }

    private long calcRestaurantAmount(long tipAmount, long restaurantId) {
        var isLoyalty = loyaltyRepo.isLoyalty(restaurantId);
        return isLoyalty ? floorPercent(tipAmount, RESTAURANT_PERCENT) : 0L;
    }

    private long calcCourierBonus(long tipAmount, Delivery delivery) {
        return delivery.isHardDelivery() ? floorPercent(tipAmount, COURIER_BONUS_PERCENT) : 0L;
    }

    private long calcPlatformAmount(long tipAmount, long bonus) {
        long platformBase = floorPercent(tipAmount, PLATFORM_PERCENT);
        return platformBase - Math.min(platformBase, bonus);
    }

    private long floorPercent(long amount, long percent) {
        return amount * percent / 100;
    }

    record Delivery(long orderId, long courierId, long restaurantId, boolean isHardDelivery) {}

    record DistributionResult(long platform, long restaurant, long courier) {}
}
