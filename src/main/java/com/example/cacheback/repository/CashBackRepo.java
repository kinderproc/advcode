package com.example.cacheback.repository;

import com.example.cacheback.model.Category;

import java.util.Map;

public class CashBackRepo {

    private static final Map<String, Integer> byCategories = Map.of(
            "ENTERTAINMENT", 1,
            "FOOD", 5,
            "TRAVEL", 10,
            "OTHER", 1
    );

    private static final Map<String, String> typeByUser = Map.of(
        "6ca51e1b-19ab-4ec1-8b4f-e9a43c5ee2f6", "FIXED",
        "2ec2ad0e-a6ae-459c-903f-ecd0553398b4", "CATEGORY",
        "4173cb65-d0ef-485a-9874-f3dfb190657b", "FIXED",
        "e730e1e6-8b81-4ba6-b96c-94bce90a56ac", "CATEGORY"
    );

    public Integer getCashPercentByCategory(Category category) {
        return byCategories.get(category.toString());
    }

    public String getCashTypeByClientId(String userId) {
        return typeByUser.get(userId);
    }
}
