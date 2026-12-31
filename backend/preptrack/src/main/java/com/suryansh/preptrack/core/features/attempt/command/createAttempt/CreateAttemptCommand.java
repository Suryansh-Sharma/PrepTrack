package com.suryansh.preptrack.core.features.attempt.command.createAttempt;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import jakarta.validation.constraints.*;

import java.time.Instant;

import com.suryansh.preptrack.core.features.attempt.command.AttemptDetailsCommand;

public record CreateAttemptCommand(

        @NotNull(message = "Problem ID is required")
        Integer problemId,

        @NotNull(message = "Attempted on date is required")
        Instant attemptedOn,

        @NotNull(message = "Time taken is required")
        @PositiveOrZero(message = "Time taken cannot be negative")
        Integer timeTakenMinutes,

        @NotNull(message = "Confidence is required")
        @Min(value = 1, message = "Confidence must be at least 1")
        @Max(value = 5, message = "Confidence must not exceed 5")
        Integer confidence,

        @NotBlank(message = "Assistance level is required")
        @Size(max = 50, message = "Assistance level must not exceed 50 characters")
        String assistanceLevel,

        @NotNull(message = "Result is required")
        Attempt.RESULT result,

        @Size(max = 2000, message = "Approach notes must not exceed 2000 characters")
        String approachNotes,

        @Size(max = 10000, message = "Solution code must not exceed 10000 characters")
        String solutionCode,

        @NotBlank(message = "Language is required")
        @Size(max = 50, message = "Language must not exceed 50 characters")
        String language
) implements AttemptDetailsCommand {
}
