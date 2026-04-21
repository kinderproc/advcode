package com.example.discount.service.model;

import java.util.UUID;

public record Position(
    UUID id,
    long price,
    long finalPrice
) {}
