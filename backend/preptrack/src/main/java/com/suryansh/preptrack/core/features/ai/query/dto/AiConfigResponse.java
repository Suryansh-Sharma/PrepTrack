package com.suryansh.preptrack.core.features.ai.query.dto;

import com.suryansh.preptrack.core.features.ai.domain.UserAiConfig;

import java.time.Instant;

public record AiConfigResponse(
        boolean configured,
        String provider,
        String baseUrl,
        String model,
        String keyHint,
        Instant updatedAt
) {
    public static AiConfigResponse notConfigured() {
        return new AiConfigResponse(false, null, null, null, null, null);
    }

    public static AiConfigResponse fromEntity(UserAiConfig config) {
        return new AiConfigResponse(
                true,
                config.getProvider(),
                config.getBaseUrl(),
                config.getModel(),
                config.getKeyHint(),
                config.getUpdatedAt()
        );
    }
}
