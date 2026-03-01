package com.example.delivery.calculation;

import com.example.delivery.model.Delivery;

public class CalculationState {
    private long tipAmount;
    private Delivery delivery;
    private long platformAmount;
    private long restaurantAmount;
    private long courierAmount;

    public long getTipAmount() {
        return tipAmount;
    }

    public void setTipAmount(long tipAmount) {
        this.tipAmount = tipAmount;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public long getPlatformAmount() {
        return platformAmount;
    }

    public void setPlatformAmount(long platformAmount) {
        this.platformAmount = platformAmount;
    }

    public long getRestaurantAmount() {
        return restaurantAmount;
    }

    public void setRestaurantAmount(long restaurantAmount) {
        this.restaurantAmount = restaurantAmount;
    }

    public long getCourierAmount() {
        return courierAmount;
    }

    public void setCourierAmount(long courierAmount) {
        this.courierAmount = courierAmount;
    }
}
