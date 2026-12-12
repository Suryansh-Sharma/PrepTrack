package com.suryansh.preptrack.core.features.problems.command.addProblemBulk;

import com.suryansh.preptrack.core.features.problems.command.addProblem.AddProblemCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AddProblemBulkCommand(
        @NotEmpty(message = "Problems list cannot be empty")
        @Size(max = 100, message = "You can add a maximum of 100 problems at once")
        List<@Valid AddProblemCommand> problems) {
}
