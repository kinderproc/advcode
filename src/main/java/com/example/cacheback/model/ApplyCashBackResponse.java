package com.example.cacheback.model;

import java.util.List;

public record ApplyCashBackResponse (List<Transaction> transactions, long total) {}
