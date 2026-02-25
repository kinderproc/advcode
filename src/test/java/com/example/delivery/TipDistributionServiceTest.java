package com.example.delivery;

import com.example.delivery.TipDistributionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TipDistributionServiceTest {
    @Mock
    LoyaltyRepo loyaltyRepo;
    @InjectMocks
    private TipDistributionService sut;

    @Test
    void distribute_whenNegativeTip_thenException() {
        var thrown  = assertThrows(DistributionException.class, () -> sut.distribute(-1500, new TipDistributionService.Delivery(1L,
                1L, 1L, false)));
        assertEquals("DS-001", thrown.getCode());
    }

    @Test
    void distribute_whenNullDelivery_thenException() {
        var thrown  = assertThrows(DistributionException.class, () -> sut.distribute(1500, null));
        assertEquals("DS-002", thrown.getCode());
    }

    @Test
    void distribute_whenZeroTip_thenZeroAmounts() {
        var distribution = sut.distribute(0, new TipDistributionService.Delivery(1L,
                1L, 1L, false));
        assertEquals(0L, distribution.courier());
        assertEquals(0L, distribution.platform());
        assertEquals(0L, distribution.restaurant());
    }

    @Test
    void distribute_whenLoyalty_thenAmountCorrect() {
        var amount = 1500L;
        var expectedRestaurant = amount * TipDistributionService.RESTAURANT_PERCENT / 100;
        var expectedPlatform = amount * TipDistributionService.PLATFORM_PERCENT / 100;
        var expectedCourier = amount - expectedPlatform - expectedRestaurant;

        when(loyaltyRepo.isLoyalty(eq(1L))).thenReturn(true);
        var distribution = sut.distribute(amount, new TipDistributionService.Delivery(1L,
                1L, 1L, false));

        assertEquals(expectedRestaurant, distribution.restaurant());
        assertEquals(expectedPlatform, distribution.platform());
        assertEquals(expectedCourier, distribution.courier());
    }

    @Test
    void distribute_whenHard_thenAmountCorrect() {
        var amount = 1500L;
        var expectedRestaurant = 0L;
        var courierBonus = amount * TipDistributionService.COURIER_BONUS_PERCENT / 100;
        var platformBase = amount * TipDistributionService.PLATFORM_PERCENT / 100;
        var expectedPlatform = platformBase - Math.min(platformBase, courierBonus);
        var expectedCourier = amount - expectedPlatform - expectedRestaurant;

        when(loyaltyRepo.isLoyalty(eq(1L))).thenReturn(false);
        var distribution = sut.distribute(amount, new TipDistributionService.Delivery(1L,
                1L, 1L, true));

        assertEquals(expectedRestaurant, distribution.restaurant());
        assertEquals(expectedPlatform, distribution.platform());
        assertEquals(expectedCourier, distribution.courier());
        assertEquals(amount, distribution.platform() + distribution.restaurant() + distribution.courier());
    }

}