package com.suryansh.preptrack.core.features.problems.command.addToUser;

import jakarta.validation.constraints.NotNull;

public record AddToUserCommand(@NotNull(message = "problemId can't be null") Integer problemId, String personalNotes) {
}
