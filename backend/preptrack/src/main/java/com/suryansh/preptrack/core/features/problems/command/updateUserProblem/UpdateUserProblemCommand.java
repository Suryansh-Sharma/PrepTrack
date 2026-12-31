package com.suryansh.preptrack.core.features.problems.command.updateUserProblem;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateUserProblemCommand(@NotNull @Min(value = 0,message = "problemId can't be negative") Integer problemId, boolean isArchived, String note) {
}
