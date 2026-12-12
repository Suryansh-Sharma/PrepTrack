package com.suryansh.preptrack.core.features.reviews.query.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ReviewHistoryResponseDto(
        Integer id,
        Integer problemId,
        String problemTitle,
        Instant reviewedAt,
        Integer intervalDays,
        Integer repetition,
        BigDecimal easeFactor,
        Boolean lapsed
) {
}