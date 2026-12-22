package com.example.claims.metrics.dto;

/** Open tasks wait for pickup, pending ones have an officer, and completed ones are settled or rejected. */
public record MetricsResponse(
        long openTasks,
        long pendingTasks,
        long myPendingTasks,
        long completedTasks,
        long myCompletedTasks) {
}
