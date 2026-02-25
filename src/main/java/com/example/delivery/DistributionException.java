package com.example.delivery;

public class DistributionException extends RuntimeException{
    private final String code;

    public DistributionException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
