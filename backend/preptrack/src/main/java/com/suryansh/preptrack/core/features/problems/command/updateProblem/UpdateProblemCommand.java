package com.suryansh.preptrack.core.features.problems.command.updateProblem;

import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateProblemCommand(

        @NotBlank(message = "Title is required") @Size(max = 255, message = "Title must not exceed 255 characters") String title,

        @NotBlank(message = "Topic is required") @Size(max = 100, message = "Topic must not exceed 100 characters") String topic,

        @NotNull(message = "Difficulty is required") CatalogProblem.Difficulty difficulty,

        @NotBlank(message = "External link is required") @Size(max = 512, message = "External link must not exceed 512 characters") String externalLink,

        @Size(max = 50, message = "Source must not exceed 50 characters") String source,

        @Size(max = 100, message = "External problem ID must not exceed 100 characters") String externalProblemId

) {
}
