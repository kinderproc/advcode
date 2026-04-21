package com.example.discount.service;

import com.example.discount.service.exception.DiscountNotFoundException;
import com.example.discount.service.exception.StrategyNotDefinedException;
import com.example.discount.service.model.DiscountType;
import com.example.discount.service.model.Position;
import com.example.discount.service.model.UserDiscount;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DiscountServiceTest {
    DiscountService sut;

    @Test
    @DisplayName("Fixed discount = 10r, prices = 20r, 30r -> final prices = 16r, 24r")
    void applyDiscount_happy1() {
        long discount = 10000;
        UUID userId = UUID.randomUUID();
        DiscountStrategy fixedStrategy = Mockito.mock(DiscountStrategy.class);
        DiscountStrategy percentStrategy = Mockito.mock(DiscountStrategy.class);
        Map<DiscountType, DiscountStrategy> strategies = Map.of(
                DiscountType.FIXED, fixedStrategy,
                DiscountType.PERCENT, percentStrategy
        );
        UserDiscountService userDiscountService = Mockito.mock(UserDiscountService.class);
        UserDiscount userDiscount = new UserDiscount(DiscountType.FIXED, discount);
        List<Position> cart = List.of(
            new Position(UUID.randomUUID(), 2000, 0),
            new Position(UUID.randomUUID(), 3000, 0)
        );
        sut = new DiscountService(strategies, userDiscountService);

        when(userDiscountService.getDiscount(any())).thenReturn(userDiscount);
        List<Position> discounted = List.of(
            new Position(cart.get(0).id(), 2000, 1600),
            new Position(cart.get(1).id(), 3000, 2400)
        );;
        when(fixedStrategy.applyDiscount(eq(cart), eq(discount))).thenReturn(discounted);

        var res = sut.applyDiscount(userId, cart);

        assertEquals(res.discounted().size(), cart.size());
        assertEquals(cart.get(0).id(), res.discounted().get(0).id());
        assertEquals(cart.get(1).id(), res.discounted().get(1).id());
        assertEquals(1600, res.discounted().get(0).finalPrice());
        assertEquals(2400, res.discounted().get(1).finalPrice());
        assertEquals(4000, res.totalWithDiscount());
        verify(userDiscountService).getDiscount(eq(userId));
        verify(fixedStrategy).applyDiscount(eq(cart), eq(discount));
        verify(percentStrategy, never()).applyDiscount(any(), anyLong());
    }

    @Test
    @DisplayName("Percent discount = 50%, prices = 50r, 100r -> final prices = 25r, 50r")
    void applyDiscount_happy2() {
        long discount = 50;
        UUID userId = UUID.randomUUID();
        DiscountStrategy fixedStrategy = Mockito.mock(DiscountStrategy.class);
        DiscountStrategy percentStrategy = Mockito.mock(DiscountStrategy.class);
        Map<DiscountType, DiscountStrategy> strategies = Map.of(
                DiscountType.FIXED, fixedStrategy,
                DiscountType.PERCENT, percentStrategy
        );
        UserDiscountService userDiscountService = Mockito.mock(UserDiscountService.class);
        UserDiscount userDiscount = new UserDiscount(DiscountType.PERCENT, discount);
        List<Position> cart = List.of(
                new Position(UUID.randomUUID(), 5000, 0),
                new Position(UUID.randomUUID(), 10000, 0)
        );
        sut = new DiscountService(strategies, userDiscountService);

        when(userDiscountService.getDiscount(any())).thenReturn(userDiscount);
        List<Position> discounted = List.of(
                new Position(cart.get(0).id(), 5000, 2500),
                new Position(cart.get(1).id(), 10000, 5000)
        );;
        when(percentStrategy.applyDiscount(eq(cart), eq(discount))).thenReturn(discounted);

        var res = sut.applyDiscount(userId, cart);

        assertEquals(res.discounted().size(), cart.size());
        assertEquals(cart.get(0).id(), res.discounted().get(0).id());
        assertEquals(cart.get(1).id(), res.discounted().get(1).id());
        assertEquals(2500, res.discounted().get(0).finalPrice());
        assertEquals(5000, res.discounted().get(1).finalPrice());
        assertEquals(7500, res.totalWithDiscount());
        verify(userDiscountService).getDiscount(eq(userId));
        verify(percentStrategy).applyDiscount(eq(cart), eq(discount));
        verify(fixedStrategy, never()).applyDiscount(any(), anyLong());
    }

    @Test
    @DisplayName("Apply discount throws exception if discount not found")
    void applyDiscount_error1() {
        UUID userId = UUID.randomUUID();
        UserDiscountService userDiscountService = Mockito.mock(UserDiscountService.class);
        sut = new DiscountService(Map.of(), userDiscountService);

        when(userDiscountService.getDiscount(userId)).thenReturn(null);

        Exception ex = assertThrows(DiscountNotFoundException.class, () -> sut.applyDiscount(userId, List.of()));
        assertEquals("Not found discount for user %s".formatted(userId), ex.getMessage());
    }

    @Test
    @DisplayName("Apply discount throws exception if strategy is not defined")
    void applyDiscount_error2() {
        UUID userId = UUID.randomUUID();
        UserDiscountService userDiscountService = Mockito.mock(UserDiscountService.class);
        sut = new DiscountService(Map.of(), userDiscountService);

        when(userDiscountService.getDiscount(userId)).thenReturn(new UserDiscount(DiscountType.FIXED, 10000));

        Exception ex = assertThrows(StrategyNotDefinedException.class, () -> sut.applyDiscount(userId, List.of()));
        assertEquals("Strategy is not defined for type %s".formatted(DiscountType.FIXED), ex.getMessage());
    }

}