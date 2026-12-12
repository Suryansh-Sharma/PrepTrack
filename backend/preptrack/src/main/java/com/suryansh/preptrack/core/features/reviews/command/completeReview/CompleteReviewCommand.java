package com.suryansh.preptrack.core.features.reviews.command.completeReview;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

import com.suryansh.preptrack.core.features.attempt.command.AttemptDetailsCommand;
import jakarta.validation.constraints.*;

public record CompleteReviewCommand(
        @NotNull(message = "Confidence is required")
        @Min(value = 1, message = "Confidence must be at least 1")
        @Max(value = 5, message = "Confidence must not exceed 5")
        Integer confidence
) {
}