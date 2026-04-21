package com.example.discount.service.impl;

import com.example.discount.service.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FixedDiscountTest {

    private final FixedDiscount sut = new FixedDiscount();

    @Test
    @DisplayName("Fixed discount = 10r, prices = 20r, 30r -> final prices = 16r, 24r")
    void applyDiscount_happy1() {
        var cart = List.of(
            new Position(UUID.randomUUID(), 2000, 0),
            new Position(UUID.randomUUID(), 3000, 0)
        );
        var discount = 1000;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(cart.get(1).id(), res.get(1).id());
        assertEquals(1600, res.get(0).finalPrice());
        assertEquals(2400, res.get(1).finalPrice());
        assertEquals(4000, res.stream().map(Position::finalPrice).reduce(0L, Long::sum));
    }

    @Test
    @DisplayName("Fixed discount = 10r, prices = 1r, 99r -> final prices = 0.9r, 89.10r")
    void applyDiscount_happy2() {
        var cart = List.of(
            new Position(UUID.randomUUID(), 100, 0),
            new Position(UUID.randomUUID(), 9900, 0)
        );
        var discount = 1000;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(cart.get(1).id(), res.get(1).id());
        assertEquals(90, res.get(0).finalPrice());
        assertEquals(8910, res.get(1).finalPrice());
        assertEquals(9000, res.stream().map(Position::finalPrice).reduce(0L, Long::sum));
    }

    @Test
    @DisplayName("Fixed discount = 10r, prices = 0r, 0r -> final prices = 0r, 0r")
    void applyDiscount_happy3() {
        var cart = List.of(
                new Position(UUID.randomUUID(), 0, 0),
                new Position(UUID.randomUUID(), 0, 0)
        );
        var discount = 1000;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(cart.get(1).id(), res.get(1).id());
        assertEquals(0, res.get(0).finalPrice());
        assertEquals(0, res.get(1).finalPrice());
    }

    @Test
    @DisplayName("Fixed discount = 10r, prices = 1r, 2r -> final prices = 0r, 0r")
    void applyDiscount_happy4() {
        var cart = List.of(
                new Position(UUID.randomUUID(), 100, 0),
                new Position(UUID.randomUUID(), 200, 0)
        );
        var discount = 1000;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(cart.get(1).id(), res.get(1).id());
        assertEquals(0, res.get(0).finalPrice());
        assertEquals(0, res.get(1).finalPrice());
    }

    @Test
    @DisplayName("Fixed discount = 10r, prices = 20r -> final prices = 10r")
    void applyDiscount_happy5() {
        var cart = List.of(
                new Position(UUID.randomUUID(), 2000, 0)
        );
        var discount = 1000;
        var res = sut.applyDiscount(cart, discount);
        assertEquals(cart.size(), res.size());
        assertEquals(cart.get(0).id(), res.get(0).id());
        assertEquals(1000, res.getFirst().finalPrice());
    }

    @Test
    @DisplayName("Empty cart returns empty cart")
    void applyDiscount_happy6() {
        var discount = 1000;
        var res = sut.applyDiscount(List.of(), discount);
        assertEquals(0, res.size());
    }
}