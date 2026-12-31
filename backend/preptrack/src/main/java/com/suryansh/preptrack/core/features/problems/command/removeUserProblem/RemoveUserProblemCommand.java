package com.suryansh.preptrack.core.features.problems.command.removeUserProblem;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RemoveUserProblemCommand(
        @NotNull 
        @Min(value = 0, message = "problemId can't be negative") 
        Integer problemId
) {
}
