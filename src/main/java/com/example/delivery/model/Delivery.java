package com.example.delivery.model;

public record Delivery(long orderId, long courierId, long restaurantId, boolean isHardDelivery) {}
