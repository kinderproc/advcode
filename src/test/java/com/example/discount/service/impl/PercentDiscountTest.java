package com.example.discount.service.impl;

import com.example.discount.service.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PercentDiscountTest {

    private final PercentDiscount sut = new PercentDiscount();

    @Test
    @DisplayName("Percent discount = 50%, prices = 50r, 100r -> final prices = 25r, 50r")
    void applyDiscount_happy1() {
        var cart = List.of(
                new Position(UUID.randomUUID(), 5000, 0),
                new Position(UUID.randomUUID(), 10000, 0)
        );
        var discount = 50;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(cart.get(1).id(), res.get(1).id());
        assertEquals(2500, res.get(0).finalPrice());
        assertEquals(5000, res.get(1).finalPrice());
        assertEquals(7500, res.stream().map(Position::finalPrice).reduce(0L, Long::sum));
    }

    @Test
    @DisplayName("Percent discount = 50%, prices = 0r, 0r -> final prices = 0r, 0r")
    void applyDiscount_happy3() {
        var cart = List.of(
                new Position(UUID.randomUUID(), 0, 0),
                new Position(UUID.randomUUID(), 0, 0)
        );
        var discount = 50;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(cart.get(1).id(), res.get(1).id());
        assertEquals(0, res.get(0).finalPrice());
        assertEquals(0, res.get(1).finalPrice());
    }

    @Test
    @DisplayName("Percent discount = 50%, prices = 20r -> position discounts = 10r")
    void applyDiscount_happy5() {
        var cart = List.of(
                new Position(UUID.randomUUID(), 2000, 0)
        );
        var discount = 50;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(1000, res.getFirst().finalPrice());
    }

    @Test
    @DisplayName("Percent discount = 17%, prices = 50r, 100r -> final prices = 41.5r, 83r")
    void applyDiscount_happy6() {
        var cart = List.of(
                new Position(UUID.randomUUID(), 5000, 0),
                new Position(UUID.randomUUID(), 10000, 0)
        );
        var discount = 17;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(cart.get(1).id(), res.get(1).id());
        assertEquals(4150, res.get(0).finalPrice());
        assertEquals(8300, res.get(1).finalPrice());
    }

    @Test
    @DisplayName("Empty cart returns empty cart")
    void applyDiscount_happy7() {
        var discount = 1000;
        var res = sut.applyDiscount(List.of(), discount);
        assertEquals(0, res.size());
    }

}