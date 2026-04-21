package com.example.discount.service.exception;

public class DiscountNotFoundException extends RuntimeException {

    public DiscountNotFoundException(String msg) {
        super(msg);
    }
}
