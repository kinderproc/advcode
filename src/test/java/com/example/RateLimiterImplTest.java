package com.example;

import jdk.jfr.Description;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RateLimiterImplTest {

    @Test()
    @Description("Хеппи кейз")
    void test1() throws InterruptedException {
        RateLimiter sut = new RateLimiterImpl();

        assertEquals(true, sut.isAllowed("user-1", 2, 1000));
        assertEquals(true, sut.isAllowed("user-1", 2, 1000));
        assertEquals(false, sut.isAllowed("user-1", 2, 1000));

        Thread.sleep(1000);

        assertEquals(true, sut.isAllowed("user-1", 2, 1000));
        assertEquals(true, sut.isAllowed("user-1", 2, 1000));
        assertEquals(false, sut.isAllowed("user-1", 2, 1000));
    }

    @Test()
    @Description("Хеппи кейз 2")
    void test2() throws InterruptedException {
        RateLimiter sut = new RateLimiterImpl();

        assertEquals(true, sut.isAllowed("user-1", 2, 1000));
        assertEquals(true, sut.isAllowed("user-1", 2, 1000));
        assertEquals(false, sut.isAllowed("user-1", 2, 1000));
        assertEquals(true, sut.isAllowed("user-2", 2, 1000));
        assertEquals(true, sut.isAllowed("user-2", 2, 1000));
        assertEquals(false, sut.isAllowed("user-1", 2, 1000));
    }

}