package com.example.claims.dashboard.dto;

import java.math.BigDecimal;

public record QueueSummary(long claims, BigDecimal exposure) {
}
