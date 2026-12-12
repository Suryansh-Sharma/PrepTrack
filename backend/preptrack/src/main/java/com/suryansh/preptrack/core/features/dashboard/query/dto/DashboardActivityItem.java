package com.suryansh.preptrack.core.features.dashboard.query.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DashboardActivityItem(
        String type,
        Integer problemId,
        String problemTitle,
        String result,
        String rating,
        Instant occurredAt
) {}
