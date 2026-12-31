package com.suryansh.preptrack.core.features.dashboard.query.dto;

import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

public record DashboardProgressResponse(
        ProgressPeriod period,
        List<ProgressData> data
) {

    public record ProgressData(
            LocalDate date,
            long solved,
            long attempts,
            long reviews
    ) {
    }
    @Getter
    public enum ProgressPeriod {

        SEVEN_DAYS("7d"),
        THIRTY_DAYS("30d"),
        NINETY_DAYS("90d"),
        ONE_YEAR("1y");

        private final String value;

        ProgressPeriod(String value) {
            this.value = value;
        }
    }
}