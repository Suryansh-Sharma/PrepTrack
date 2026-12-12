package com.suryansh.preptrack.core.features.reviews.query.dto;

import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.reviews.domain.ReviewSchedule;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ReviewResponseDto(
        Integer id,
        Integer problemId,
        String problemTitle,
        LocalDate nextReviewDate,
        Integer intervalDays,
        Integer repetition,
        BigDecimal easeFactor,
        Boolean lapsed,
        Instant completedAt,
        Instant lastReviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static ReviewResponseDto toResponse(ReviewSchedule review) {

        CatalogProblem problem = review.getProblem();

        return new ReviewResponseDto(
                review.getId(),
                problem.getId(),
                problem.getTitle(),
                review.getNextReviewDate(),
                review.getIntervalDays(),
                review.getRepetition(),
                review.getEaseFactor(),
                review.getLapsed(),
                review.getCompletedAt(),
                review.getLastReviewedAt(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}