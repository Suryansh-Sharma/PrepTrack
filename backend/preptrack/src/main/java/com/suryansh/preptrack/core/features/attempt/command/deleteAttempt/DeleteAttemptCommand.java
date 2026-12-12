package com.suryansh.preptrack.core.features.attempt.command.deleteAttempt;

import jakarta.validation.constraints.NotNull;

public record DeleteAttemptCommand(
        @NotNull(message = "Attempt Id can't be null")
        Integer attemptId
) {
}
