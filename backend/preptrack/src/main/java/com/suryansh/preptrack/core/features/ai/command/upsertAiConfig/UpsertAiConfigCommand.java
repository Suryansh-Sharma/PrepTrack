package com.suryansh.preptrack.core.features.ai.command.upsertAiConfig;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpsertAiConfigCommand(
        @NotBlank(message = "Provider is required")
        @Size(max = 50, message = "Provider must not exceed 50 characters")
        String provider,

        @NotBlank(message = "Base URL is required")
        @Size(max = 255, message = "Base URL must not exceed 255 characters")
        String baseUrl,

        @NotBlank(message = "Model is required")
        @Size(max = 100, message = "Model must not exceed 100 characters")
        String model,

        @NotBlank(message = "API key is required")
        @Size(max = 512, message = "API key must not exceed 512 characters")
        String apiKey
) {
}
