package com.example.claims.dashboard.dto;

import java.util.List;

/** The queue is shared by every team, so it is separate from the officers' own figures. */
public record DashboardResponse(QueueSummary queue, List<OfficerSummary> officers) {
}
